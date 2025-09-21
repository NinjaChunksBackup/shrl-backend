package com.aurionpro.payroll.service;

import com.aurionpro.payroll.dto.response.BankAccountUpdateResponse;
import com.aurionpro.payroll.entity.BankAccountUpdateRequest;
import com.aurionpro.payroll.entity.Employee;
import com.aurionpro.payroll.entity.WorkflowStatus;
import com.aurionpro.payroll.exception.InvalidStateException;
import com.aurionpro.payroll.mapper.ApplicationMapper;
import com.aurionpro.payroll.repository.BankAccountUpdateRequestRepository;
import com.aurionpro.payroll.repository.BankAdminOrganizationAssignmentRepository;
import com.aurionpro.payroll.repository.EmployeeRepository;
import com.aurionpro.payroll.security.SecurityUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BankAccountUpdateService {

    private final BankAccountUpdateRequestRepository bankRequestRepository;
    private final EmployeeRepository employeeRepository;
    private final BankAdminOrganizationAssignmentRepository assignmentRepository;
    private final ApplicationMapper applicationMapper;

    @Transactional(readOnly = true)
    public List<BankAccountUpdateResponse> getPendingBankUpdateRequests() {
        List<UUID> managedOrgIds = getManagedOrganizationIdsForBankAdmin();
        if (managedOrgIds.isEmpty()) {
            return List.of();
        }
        return bankRequestRepository.findAllByStatusAndOrganizationIdIn(WorkflowStatus.PENDING_APPROVAL, managedOrgIds)
                .stream()
                .map(applicationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public BankAccountUpdateResponse approveBankUpdateRequest(UUID requestId) {
        List<UUID> managedOrgIds = getManagedOrganizationIdsForBankAdmin();
        UUID bankAdminUserId = SecurityUtils.getCurrentUserId();

        BankAccountUpdateRequest request = bankRequestRepository.findById(requestId)
            .orElseThrow(() -> new EntityNotFoundException("Bank account update request not found."));
        
        if (!managedOrgIds.contains(request.getEmployee().getOrganizationId())) {
            throw new AccessDeniedException("You are not authorized to manage this organization's requests.");
        }
        
        if (request.getStatus() != WorkflowStatus.PENDING_APPROVAL) {
            throw new InvalidStateException("This request is no longer pending approval.");
        }

        Employee employee = request.getEmployee();
        employee.setBankAccountDetailsEncrypted(request.getNewBankDetailsEncrypted());
        employee.setUpdatedAt(OffsetDateTime.now());
        employeeRepository.save(employee);

        request.setStatus(WorkflowStatus.APPROVED);
        request.setReviewedByUserId(bankAdminUserId);
        request.setReviewedAt(OffsetDateTime.now());
        
        return applicationMapper.toDto(bankRequestRepository.save(request));
    }
    
    @Transactional
    public BankAccountUpdateResponse rejectBankUpdateRequest(UUID requestId, String reason) {
        List<UUID> managedOrgIds = getManagedOrganizationIdsForBankAdmin();
        UUID bankAdminUserId = SecurityUtils.getCurrentUserId();

        BankAccountUpdateRequest request = bankRequestRepository.findById(requestId)
            .orElseThrow(() -> new EntityNotFoundException("Bank account update request not found."));

        if (!managedOrgIds.contains(request.getEmployee().getOrganizationId())) {
            throw new AccessDeniedException("You are not authorized to manage this organization's requests.");
        }

        if (request.getStatus() != WorkflowStatus.PENDING_APPROVAL) {
            throw new InvalidStateException("This request is no longer pending approval.");
        }

        request.setStatus(WorkflowStatus.REJECTED);
        request.setRejectionReason(reason);
        request.setReviewedByUserId(bankAdminUserId);
        request.setReviewedAt(OffsetDateTime.now());
        
        return applicationMapper.toDto(bankRequestRepository.save(request));
    }

    private List<UUID> getManagedOrganizationIdsForBankAdmin() {
        UUID bankAdminId = SecurityUtils.getCurrentUserId();
        return assignmentRepository.findByUserId(bankAdminId).stream()
                .map(assignment -> assignment.getOrganization().getId())
                .collect(Collectors.toList());
    }
}