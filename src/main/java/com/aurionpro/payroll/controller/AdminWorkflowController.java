package com.aurionpro.payroll.controller;

import com.aurionpro.payroll.dto.request.AdminRejectionRequest;
import com.aurionpro.payroll.dto.response.*;
import com.aurionpro.payroll.service.AdminWorkflowFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/workflows")
@RequiredArgsConstructor
@Tag(name = "Admin: Workflow Controller", description = "Endpoints for Bank Admins to manage all pending approval workflows.")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('BANK_ADMIN')")
public class AdminWorkflowController {

    private final AdminWorkflowFacade adminWorkflowFacade;

    @GetMapping("/disbursements/pending")
    @Operation(summary = "Get all pending disbursement batches")
    public ResponseEntity<List<DisbursementBatchResponse>> getPendingDisbursementBatches() {
        return ResponseEntity.ok(adminWorkflowFacade.getPendingDisbursementBatches());
    }

    @PutMapping("/disbursements/{batchId}/approve")
    @Operation(summary = "Approve a disbursement batch")
    public ResponseEntity<DisbursementBatchResponse> approveDisbursementBatch(@PathVariable UUID batchId) {
        return ResponseEntity.ok(adminWorkflowFacade.approveDisbursementBatch(batchId));
    }

    @PutMapping("/disbursements/{batchId}/reject")
    @Operation(summary = "Reject a disbursement batch")
    public ResponseEntity<DisbursementBatchResponse> rejectDisbursementBatch(@PathVariable UUID batchId, @Valid @RequestBody AdminRejectionRequest rejectionRequest) {
        return ResponseEntity.ok(adminWorkflowFacade.rejectDisbursementBatch(batchId, rejectionRequest.getReason()));
    }
    @GetMapping("/organization-onboarding/pending")
    @Operation(summary = "Get pending Organization onboarding requests")
    public ResponseEntity<List<OrganizationOnboardingAppResponse>> getPendingOrganizationOnboardingRequests() {
        return ResponseEntity.ok(adminWorkflowFacade.getPendingOrganizationOnboardingRequests());
    }
    
    @PutMapping("/organization-onboarding/{applicationId}/approve")
    @Operation(summary = "Approve an Organization's onboarding")
    public ResponseEntity<OrganizationResponse> approveOrganizationOnboarding(@PathVariable UUID applicationId) {
        return ResponseEntity.ok(adminWorkflowFacade.approveOrganizationOnboarding(applicationId));
    }
    
    @PutMapping("/organization-onboarding/{applicationId}/reject")
    @Operation(summary = "Reject an Organization's onboarding")
    public ResponseEntity<OrganizationResponse> rejectOrganizationOnboarding(@PathVariable UUID applicationId, @Valid @RequestBody AdminRejectionRequest rejectionRequest) {
        return ResponseEntity.ok(adminWorkflowFacade.rejectOrganizationOnboarding(applicationId, rejectionRequest.getReason()));
    }

    @GetMapping("/employee-applications/pending")
    @Operation(summary = "Get all pending employee bank account applications")
    public ResponseEntity<List<BankAccountApplicationResponse>> getPendingEmployeeApplications() {
        return ResponseEntity.ok(adminWorkflowFacade.getPendingEmployeeApplications());
    }

    @PutMapping("/employee-applications/{applicationId}/approve")
    @Operation(summary = "Approve an employee bank account application")
    public ResponseEntity<BankAccountApplicationResponse> approveEmployeeApplication(@PathVariable UUID applicationId) {
        return ResponseEntity.ok(adminWorkflowFacade.approveEmployeeApplication(applicationId));
    }

    @PutMapping("/employee-applications/{applicationId}/reject")
    @Operation(summary = "Reject an employee bank account application")
    public ResponseEntity<BankAccountApplicationResponse> rejectEmployeeApplication(@PathVariable UUID applicationId, @Valid @RequestBody AdminRejectionRequest rejectionRequest) {
        return ResponseEntity.ok(adminWorkflowFacade.rejectEmployeeApplication(applicationId, rejectionRequest.getReason()));
    }

    @GetMapping("/org-change-requests/pending")
    @Operation(summary = "Get all pending organization change requests")
    public ResponseEntity<List<OrganizationChangeRequestResponse>> getPendingChangeRequests() {
        return ResponseEntity.ok(adminWorkflowFacade.getPendingChangeRequests());
    }

    @PutMapping("/org-change-requests/{requestId}/approve")
    @Operation(summary = "Approve an organization change request")
    public ResponseEntity<OrganizationChangeRequestResponse> approveChangeRequest(@PathVariable UUID requestId) {
        return ResponseEntity.ok(adminWorkflowFacade.approveChangeRequest(requestId));
    }

    @PutMapping("/org-change-requests/{requestId}/reject")
    @Operation(summary = "Reject an organization change request")
    public ResponseEntity<OrganizationChangeRequestResponse> rejectChangeRequest(@PathVariable UUID requestId, @Valid @RequestBody AdminRejectionRequest rejectionRequest) {
        return ResponseEntity.ok(adminWorkflowFacade.rejectChangeRequest(requestId, rejectionRequest.getReason()));
    }
    @GetMapping("/bank-account-updates/pending")
    @Operation(summary = "Get all pending bank account UPDATE requests")
    public ResponseEntity<List<BankAccountUpdateResponse>> getPendingBankUpdateRequests() {
        return ResponseEntity.ok(adminWorkflowFacade.getPendingBankUpdateRequests());
    }

    @PutMapping("/bank-account-updates/{requestId}/approve")
    @Operation(summary = "Approve an employee's bank account update request")
    public ResponseEntity<BankAccountUpdateResponse> approveBankUpdateRequest(@PathVariable UUID requestId) {
        return ResponseEntity.ok(adminWorkflowFacade.approveBankUpdateRequest(requestId));
    }
    
    @PutMapping("/bank-account-updates/{requestId}/reject")
    @Operation(summary = "Reject an employee's bank account update request")
    public ResponseEntity<BankAccountUpdateResponse> rejectBankUpdateRequest(@PathVariable UUID requestId, @Valid @RequestBody AdminRejectionRequest rejectionRequest) {
        return ResponseEntity.ok(adminWorkflowFacade.rejectBankUpdateRequest(requestId, rejectionRequest.getReason()));
    }
}