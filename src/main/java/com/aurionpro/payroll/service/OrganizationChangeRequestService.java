package com.aurionpro.payroll.service;

import com.aurionpro.payroll.dto.request.OrganizationNameChangeRequest;
import com.aurionpro.payroll.dto.response.OrganizationChangeRequestResponse;
import com.aurionpro.payroll.entity.Organization;
import com.aurionpro.payroll.entity.OrganizationChangeRequest;
import com.aurionpro.payroll.entity.WorkflowStatus;
import com.aurionpro.payroll.exception.DuplicateRequestException;
import com.aurionpro.payroll.exception.InvalidStateException;
import com.aurionpro.payroll.mapper.ApplicationMapper;
import com.aurionpro.payroll.repository.BankAdminOrganizationAssignmentRepository;
import com.aurionpro.payroll.repository.EmployeeRepository;
import com.aurionpro.payroll.repository.OrganizationChangeRequestRepository;
import com.aurionpro.payroll.repository.OrganizationRepository;
import com.aurionpro.payroll.security.SecurityUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrganizationChangeRequestService {

    private final OrganizationRepository organizationRepository;
    private final OrganizationChangeRequestRepository requestRepository;
    private final EmployeeRepository employeeRepository;
    private final BankAdminOrganizationAssignmentRepository assignmentRepository;
    private final ApplicationMapper applicationMapper;

    @Transactional
    public OrganizationChangeRequestResponse requestNameChange(OrganizationNameChangeRequest request) {
        UUID organizationId = getCurrentUsersOrganizationId();
        UUID currentUserId = SecurityUtils.getCurrentUserId();

        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Organization not found for current user."));

        Optional<Organization> existingOrgWithName = organizationRepository.findByName(request.getNewName());
        if (existingOrgWithName.isPresent() && !existingOrgWithName.get().getId().equals(organizationId)) {
            throw new DuplicateRequestException("An organization with the name '" + request.getNewName() + "' already exists.");
        }

        OrganizationChangeRequest changeRequest = new OrganizationChangeRequest();
        changeRequest.setOrganization(org);
        changeRequest.setNewName(request.getNewName());
        changeRequest.setStatus(WorkflowStatus.PENDING_APPROVAL);
        changeRequest.setRequestedByUserId(currentUserId);

        return applicationMapper.toDto(requestRepository.save(changeRequest));
    }

    @Transactional(readOnly = true)
    public List<OrganizationChangeRequestResponse> getPendingNameChangeRequests() {
        List<UUID> managedOrgIds = getManagedOrganizationIdsForBankAdmin();
        if (managedOrgIds.isEmpty()) {
            return List.of();
        }
        return requestRepository.findByStatusAndOrganizationIdIn(WorkflowStatus.PENDING_APPROVAL, managedOrgIds)
                .stream()
                .map(applicationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrganizationChangeRequestResponse approveNameChangeRequest(UUID requestId) {
        List<UUID> managedOrgIds = getManagedOrganizationIdsForBankAdmin();
        UUID bankAdminUserId = SecurityUtils.getCurrentUserId();

        OrganizationChangeRequest request = requestRepository.findById(requestId)
            .orElseThrow(() -> new EntityNotFoundException("Organization change request not found."));

        Organization org = request.getOrganization();

        if (!managedOrgIds.contains(org.getId())) {
            throw new AccessDeniedException("You are not authorized to manage this organization's requests.");
        }
        if (request.getStatus() != WorkflowStatus.PENDING_APPROVAL) {
            throw new InvalidStateException("This request is no longer pending approval.");
        }

        Optional<Organization> existingOrgWithName = organizationRepository.findByName(request.getNewName());
        if (existingOrgWithName.isPresent() && !existingOrgWithName.get().getId().equals(org.getId())) {
            throw new DuplicateRequestException("An organization with the name '" + request.getNewName() + "' already exists. Cannot approve.");
        }

        org.setName(request.getNewName());
        organizationRepository.save(org);

        request.setStatus(WorkflowStatus.APPROVED);
        request.setReviewedByUserId(bankAdminUserId);
        request.setReviewedAt(OffsetDateTime.now());
        return applicationMapper.toDto(requestRepository.save(request));
    }

    @Transactional
    public OrganizationChangeRequestResponse rejectNameChangeRequest(UUID requestId, String reason) {
        List<UUID> managedOrgIds = getManagedOrganizationIdsForBankAdmin();
        UUID bankAdminUserId = SecurityUtils.getCurrentUserId();

        OrganizationChangeRequest request = requestRepository.findById(requestId)
            .orElseThrow(() -> new EntityNotFoundException("Organization change request not found."));

        if (!managedOrgIds.contains(request.getOrganization().getId())) {
            throw new AccessDeniedException("You are not authorized to manage this organization's requests.");
        }
        if (request.getStatus() != WorkflowStatus.PENDING_APPROVAL) {
            throw new InvalidStateException("This request is no longer pending approval.");
        }

        request.setStatus(WorkflowStatus.REJECTED);
        request.setRejectionReason(reason);
        request.setReviewedByUserId(bankAdminUserId);
        request.setReviewedAt(OffsetDateTime.now());
        return applicationMapper.toDto(requestRepository.save(request));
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