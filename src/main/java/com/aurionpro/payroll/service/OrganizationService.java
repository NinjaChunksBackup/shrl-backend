package com.aurionpro.payroll.service;

import com.aurionpro.payroll.config.PayrollProperties;
import com.aurionpro.payroll.dto.request.OrganizationUpdateRequest;
import com.aurionpro.payroll.dto.response.BankAdminAssignmentResponse;
import com.aurionpro.payroll.dto.response.OrganizationOnboardingAppResponse;
import com.aurionpro.payroll.dto.response.OrganizationResponse;
import com.aurionpro.payroll.entity.*;
import com.aurionpro.payroll.exception.DuplicateRequestException;
import com.aurionpro.payroll.exception.InvalidStateException;
import com.aurionpro.payroll.mapper.ApplicationMapper;
import com.aurionpro.payroll.mapper.OrganizationMapper;
import com.aurionpro.payroll.repository.*;
import com.aurionpro.payroll.security.SecurityUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final BankAdminOrganizationAssignmentRepository assignmentRepository;
    private final OrganizationBankAccountRepository bankAccountRepository;
    private final OrganizationOnboardingApplicationRepository onboardingApplicationRepository;
    private final FileUploadService fileUploadService;
    private final EmployeeRepository employeeRepository;
    private final PayrollProperties payrollProperties;
    private final OrganizationMapper organizationMapper;
    private final ApplicationMapper applicationMapper;

    public OrganizationResponse getOrganizationById(UUID orgId) {
        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new EntityNotFoundException("Organization not found with ID: " + orgId));
        return organizationMapper.toDto(org);
    }

    public List<OrganizationResponse> getAllOrganizations() {
        return organizationRepository.findAll().stream()
                .map(organizationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public BankAdminAssignmentResponse assignOrganizationToBankAdmin(UUID orgId, UUID bankAdminUserId) {
        Organization org = organizationRepository.findById(orgId)
            .orElseThrow(() -> new EntityNotFoundException("Organization not found with ID: " + orgId));
        User bankAdmin = userRepository.findById(bankAdminUserId)
            .orElseThrow(() -> new EntityNotFoundException("Bank Admin user not found with ID: " + bankAdminUserId));
        if (bankAdmin.getRole() != UserRole.BANK_ADMIN) {
            throw new IllegalArgumentException("The provided user is not a Bank Admin.");
        }
        BankAdminOrganizationAssignmentId assignmentId = new BankAdminOrganizationAssignmentId(bankAdminUserId, orgId);
        BankAdminOrganizationAssignment assignment = new BankAdminOrganizationAssignment(assignmentId, bankAdmin, org);
        return organizationMapper.toDto(assignmentRepository.save(assignment));
    }

    @Transactional
    public OrganizationResponse updateOrganization(UUID orgId, OrganizationUpdateRequest request) {
        Organization org = organizationRepository.findById(orgId)
            .orElseThrow(() -> new EntityNotFoundException("Organization not found with ID: " + orgId));
        Optional<Organization> existingOrgWithName = organizationRepository.findByName(request.getName());
        if (existingOrgWithName.isPresent() && !existingOrgWithName.get().getId().equals(orgId)) {
            throw new DuplicateRequestException("An organization with the name '" + request.getName() + "' already exists.");
        }
        org.setName(request.getName());
        return organizationMapper.toDto(organizationRepository.save(org));
    }
    
    @Transactional
    public void unassignBankAdminFromOrganization(UUID orgId, UUID bankAdminUserId) {
        long adminCount = assignmentRepository.countByOrganizationId(orgId);
        if (adminCount <= 1) {
            throw new InvalidStateException("Cannot unassign the last Bank Admin from an organization. Assign a new admin first.");
        }
        BankAdminOrganizationAssignmentId assignmentId = new BankAdminOrganizationAssignmentId(bankAdminUserId, orgId);
        if (!assignmentRepository.existsById(assignmentId)) {
            throw new EntityNotFoundException("Assignment not found for the given Bank Admin and Organization.");
        }
        assignmentRepository.deleteById(assignmentId);
    }
    
    @Transactional
    public OrganizationResponse addVerificationDocument(MultipartFile document) throws IOException {
        UUID organizationId = getCurrentUsersOrganizationId();
        Organization org = organizationRepository.findById(organizationId)
            .orElseThrow(() -> new EntityNotFoundException("Organization not found for the current user."));
        if (org.getVerificationStatus() != WorkflowStatus.PENDING_DOCUMENT_UPLOAD) {
            throw new InvalidStateException("Organization is not awaiting document upload.");
        }
        OrganizationOnboardingApplication application = onboardingApplicationRepository.findByOrganizationId(org.getId())
            .orElseThrow(() -> new EntityNotFoundException("Onboarding application not found for this organization."));
        String documentUrl = fileUploadService.uploadFile(document);
        application.setVerificationDocumentUrl(documentUrl);
        application.setStatus(WorkflowStatus.PENDING_VERIFICATION);
        onboardingApplicationRepository.save(application);
        org.setVerificationStatus(WorkflowStatus.PENDING_VERIFICATION);
        return organizationMapper.toDto(organizationRepository.save(org));
    }

    @Transactional(readOnly = true)
    public List<OrganizationOnboardingAppResponse> getPendingOnboardingRequestsForAdmin() {
        List<UUID> managedOrgIds = getManagedOrganizationIdsForBankAdmin();
        if (managedOrgIds.isEmpty()) {
            return List.of();
        }
        return onboardingApplicationRepository.findByStatusAndOrganizationIdIn(WorkflowStatus.PENDING_VERIFICATION, managedOrgIds)
                .stream()
                .map(applicationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrganizationResponse approveOnboarding(UUID applicationId) {
        List<UUID> managedOrgIds = getManagedOrganizationIdsForBankAdmin();
        User bankAdmin = userRepository.findById(SecurityUtils.getCurrentUserId())
                .orElseThrow(() -> new EntityNotFoundException("Current user not found in database."));
        OrganizationOnboardingApplication application = onboardingApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new EntityNotFoundException("Onboarding application not found with ID: " + applicationId));
        Organization org = application.getOrganization();
        if (!managedOrgIds.contains(org.getId())) {
            throw new AccessDeniedException("You are not authorized to manage this organization.");
        }
        if (application.getStatus() != WorkflowStatus.PENDING_VERIFICATION) {
            throw new InvalidStateException("Application is not pending verification. Current state: " + application.getStatus());
        }
        application.setStatus(WorkflowStatus.VERIFIED);
        application.setReviewedByUserId(bankAdmin.getId());
        application.setReviewedAt(OffsetDateTime.now());
        if (org.getVerificationStatus() != WorkflowStatus.PENDING_VERIFICATION) {
            throw new InvalidStateException("Cannot approve an organization that is not in PENDING_VERIFICATION state. Current state: " + org.getVerificationStatus());
        }
        org.setVerificationStatus(WorkflowStatus.VERIFIED);
        org.setAccountStatus(WorkflowStatus.ACTIVE);
        onboardingApplicationRepository.save(application);
        Organization updatedOrg = organizationRepository.save(org);
        if (bankAccountRepository.findByOrganizationId(org.getId()).isEmpty()) {
            OrganizationBankAccount newAccount = new OrganizationBankAccount();
            newAccount.setOrganization(updatedOrg);
            newAccount.setBalance(payrollProperties.getOrganization().getDefaultAccountBalance());
            newAccount.setUpdatedAt(OffsetDateTime.now());
            bankAccountRepository.save(newAccount);
        }
        return organizationMapper.toDto(updatedOrg);
    }
    
    @Transactional
    public OrganizationResponse rejectOnboarding(UUID applicationId, String reason) {
        List<UUID> managedOrgIds = getManagedOrganizationIdsForBankAdmin();
        User bankAdmin = userRepository.findById(SecurityUtils.getCurrentUserId())
                .orElseThrow(() -> new EntityNotFoundException("Current user not found in database."));
        OrganizationOnboardingApplication application = onboardingApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new EntityNotFoundException("Onboarding application not found with ID: " + applicationId));
        Organization org = application.getOrganization();
        if (!managedOrgIds.contains(org.getId())) {
            throw new AccessDeniedException("You are not authorized to manage this organization.");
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
        if (org.getVerificationStatus() != WorkflowStatus.PENDING_VERIFICATION) {
            throw new InvalidStateException("Cannot reject an organization that is not in PENDING_VERIFICATION state. Current state: " + org.getVerificationStatus());
        }
        org.setVerificationStatus(WorkflowStatus.REJECTED);
        onboardingApplicationRepository.save(application);
        return organizationMapper.toDto(organizationRepository.save(org));
    }

    @Transactional
    public void disableOrganization(UUID orgId) {
        Organization org = organizationRepository.findById(orgId)
            .orElseThrow(() -> new EntityNotFoundException("Organization not found with ID: " + orgId));
        org.setAccountStatus(WorkflowStatus.DISABLED);
        organizationRepository.save(org);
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