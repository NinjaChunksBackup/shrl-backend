package com.aurionpro.payroll.service;

import com.aurionpro.payroll.dto.response.BankAccountApplicationResponse;
import com.aurionpro.payroll.entity.BankAccountApplication;
import com.aurionpro.payroll.entity.Employee;
import com.aurionpro.payroll.entity.User;
import com.aurionpro.payroll.entity.UserRole;
import com.aurionpro.payroll.entity.WorkflowStatus;
import com.aurionpro.payroll.exception.DuplicateRequestException;
import com.aurionpro.payroll.exception.InvalidStateException;
import com.aurionpro.payroll.mapper.ApplicationMapper;
import com.aurionpro.payroll.repository.BankAccountApplicationRepository;
import com.aurionpro.payroll.repository.BankAdminOrganizationAssignmentRepository;
import com.aurionpro.payroll.repository.EmployeeRepository;
import com.aurionpro.payroll.repository.UserRepository;
import com.aurionpro.payroll.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.jasypt.encryption.pbe.PBEStringEncryptor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import jakarta.persistence.EntityNotFoundException;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BankAccountApplicationService {

    private final BankAccountApplicationRepository applicationRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final BankAdminOrganizationAssignmentRepository assignmentRepository;
    private final FileUploadService fileUploadService;
    private final ApplicationMapper applicationMapper;

    @Qualifier("jasyptStringEncryptor")
    private final PBEStringEncryptor stringEncryptor;

    @Transactional
    public BankAccountApplicationResponse initiateApplication(MultipartFile kycDocument) throws IOException {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        Employee employee = employeeRepository.findByUserId(currentUserId)
            .orElseThrow(() -> new EntityNotFoundException("Employee profile not found for current user."));

        if (applicationRepository.findByEmployeeId(employee.getId()).isPresent()) {
            throw new DuplicateRequestException("A bank account application for this employee already exists.");
        }
        if (employee.getBankAccountDetailsEncrypted() != null) {
            throw new InvalidStateException("This employee already has a registered bank account.");
        }

        String documentUrl = fileUploadService.uploadFile(kycDocument);

        BankAccountApplication application = new BankAccountApplication();
        application.setEmployee(employee);
        application.setKycDocumentUrl(documentUrl);
        
        if (employee.getUser().getRole() == UserRole.ORGANIZATION_ADMIN) {
            application.setStatus(WorkflowStatus.PENDING_VERIFICATION);
        } else {
            application.setStatus(WorkflowStatus.PENDING_ORG_APPROVAL);
        }

        application.setSubmittedByUserId(currentUserId);
        application.setSubmittedAt(OffsetDateTime.now());
        
        return applicationMapper.toDto(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public List<BankAccountApplicationResponse> getApplicationsPendingOrgApproval() {
        UUID organizationId = getCurrentUsersOrganizationId();
        return applicationRepository.findByStatusAndOrganizationIdIn(WorkflowStatus.PENDING_ORG_APPROVAL, List.of(organizationId))
                .stream()
                .map(applicationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public BankAccountApplicationResponse approveForBankSubmission(UUID applicationId) {
        UUID organizationId = getCurrentUsersOrganizationId();
        
        BankAccountApplication application = applicationRepository.findById(applicationId)
            .orElseThrow(() -> new EntityNotFoundException("Bank account application not found."));

        if (!application.getEmployee().getOrganizationId().equals(organizationId)) {
            throw new AccessDeniedException("You do not have permission to approve this application.");
        }

        if (application.getStatus() != WorkflowStatus.PENDING_ORG_APPROVAL) {
            throw new InvalidStateException("This application is not awaiting your approval.");
        }

        application.setStatus(WorkflowStatus.PENDING_VERIFICATION);
        return applicationMapper.toDto(applicationRepository.save(application));
    }

    @Transactional
    public BankAccountApplicationResponse rejectAtOrgLevel(UUID applicationId, String reason) {
        UUID organizationId = getCurrentUsersOrganizationId();
        UUID currentAdminUserId = SecurityUtils.getCurrentUserId();

        BankAccountApplication application = applicationRepository.findById(applicationId)
            .orElseThrow(() -> new EntityNotFoundException("Bank account application not found."));

        if (!application.getEmployee().getOrganizationId().equals(organizationId)) {
            throw new AccessDeniedException("You do not have permission to reject this application.");
        }

        if (application.getStatus() != WorkflowStatus.PENDING_ORG_APPROVAL) {
            throw new InvalidStateException("This application is not awaiting your approval.");
        }

        application.setStatus(WorkflowStatus.REJECTED);
        application.setRejectionReason(reason);
        application.setReviewedByUserId(currentAdminUserId);
        application.setReviewedAt(OffsetDateTime.now());
        return applicationMapper.toDto(applicationRepository.save(application));
    }

    @Transactional(readOnly = true)
    public List<BankAccountApplicationResponse> getApplicationsPendingBankVerification() {
        List<UUID> managedOrgIds = getManagedOrganizationIdsForBankAdmin();
        if (managedOrgIds.isEmpty()) {
            return List.of();
        }
        return applicationRepository.findByStatusAndOrganizationIdIn(WorkflowStatus.PENDING_VERIFICATION, managedOrgIds)
                .stream()
                .map(applicationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public BankAccountApplicationResponse approveApplicationAndActivateEmployee(UUID applicationId) {
        List<UUID> managedOrgIds = getManagedOrganizationIdsForBankAdmin();
        User bankAdmin = userRepository.findById(SecurityUtils.getCurrentUserId())
                .orElseThrow(() -> new EntityNotFoundException("Current user not found in database."));
        
        BankAccountApplication application = applicationRepository.findById(applicationId)
            .orElseThrow(() -> new EntityNotFoundException("Bank account application not found with ID: " + applicationId));

        if (!managedOrgIds.contains(application.getEmployee().getOrganizationId())) {
            throw new AccessDeniedException("You are not authorized to manage this organization's applications.");
        }

        if (application.getStatus() != WorkflowStatus.PENDING_VERIFICATION) {
            throw new InvalidStateException("Application is not pending verification. Current state: " + application.getStatus());
        }
        application.setStatus(WorkflowStatus.APPROVED);
        application.setReviewedByUserId(bankAdmin.getId());
        application.setReviewedAt(OffsetDateTime.now());
        
        String newAccountNumber = "BA" + UUID.randomUUID().toString().replace("-", "").substring(0, 14).toUpperCase();
        
        activateEmployee(application.getEmployee(), newAccountNumber);
        
        return applicationMapper.toDto(applicationRepository.save(application));
    }
    
    private void activateEmployee(Employee employee, String newAccountNumber) {
        if (employee.getAccountStatus() == WorkflowStatus.ACTIVE && employee.getBankAccountStatus() == WorkflowStatus.VERIFIED) {
            return;
        }
        if (employee.getAccountStatus() == WorkflowStatus.DISABLED) {
            throw new InvalidStateException("Cannot activate an employee who has been explicitly disabled.");
        }

        employee.setBankAccountDetailsEncrypted(stringEncryptor.encrypt(newAccountNumber));
        employee.setBankAccountStatus(WorkflowStatus.VERIFIED);
        employee.setAccountStatus(WorkflowStatus.ACTIVE);
        
        employeeRepository.save(employee);
    }
    
    @Transactional
    public BankAccountApplicationResponse rejectByBank(UUID applicationId, String reason) {
        List<UUID> managedOrgIds = getManagedOrganizationIdsForBankAdmin();
        User bankAdmin = userRepository.findById(SecurityUtils.getCurrentUserId())
                .orElseThrow(() -> new EntityNotFoundException("Current user not found in database."));
        BankAccountApplication application = applicationRepository.findById(applicationId)
            .orElseThrow(() -> new EntityNotFoundException("Bank account application not found with ID: " + applicationId));
        if (!managedOrgIds.contains(application.getEmployee().getOrganizationId())) {
            throw new AccessDeniedException("You are not authorized to manage this organization's applications.");
        }
        if (application.getStatus() != WorkflowStatus.PENDING_VERIFICATION) {
            throw new InvalidStateException("Application is not pending verification. Current state: " + application.getStatus());
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("A rejection reason must be provided.");
        }
        application.setStatus(WorkflowStatus.REJECTED);
        application.setReviewedByUserId(bankAdmin.getId());
        application.setReviewedAt(OffsetDateTime.now());
        application.setRejectionReason(reason);
        Employee employee = application.getEmployee();
        employee.setBankAccountStatus(WorkflowStatus.REJECTED);
        employeeRepository.save(employee);
        return applicationMapper.toDto(applicationRepository.save(application));
    }

    private UUID getCurrentUsersOrganizationId() {
        UUID userId = SecurityUtils.getCurrentUserId();
        return employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new AccessDeniedException("Authenticated user is not a registered employee of any organization."))
                .getOrganizationId();
    }

    private List<UUID> getManagedOrganizationIdsForBankAdmin() {
        UUID bankAdminId = SecurityUtils.getCurrentUserId();
        return assignmentRepository.findByUserId(bankAdminId).stream()
                .map(assignment -> assignment.getOrganization().getId())
                .collect(Collectors.toList());
    }
}