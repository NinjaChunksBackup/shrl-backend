package com.aurionpro.payroll.service;

import com.aurionpro.payroll.dto.response.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminWorkflowFacade {

    private final DisbursementService disbursementService;
    private final OrganizationService organizationService;
    private final BankAccountApplicationService bankAccountApplicationService;
    private final OrganizationChangeRequestService changeRequestService;
    private final BankAccountUpdateService bankAccountUpdateService;

    public List<DisbursementBatchResponse> getPendingDisbursementBatches() {
        return disbursementService.getPendingDisbursementBatches();
    }
    public DisbursementBatchResponse approveDisbursementBatch(UUID batchId) {
        return disbursementService.approveDisbursementBatch(batchId);
    }
    public DisbursementBatchResponse rejectDisbursementBatch(UUID batchId, String reason) {
        return disbursementService.rejectDisbursementBatch(batchId, reason);
    }

    public List<OrganizationOnboardingAppResponse> getPendingOrganizationOnboardingRequests() {
        return organizationService.getPendingOnboardingRequestsForAdmin();
    }
    public OrganizationResponse approveOrganizationOnboarding(UUID applicationId) {
        return organizationService.approveOnboarding(applicationId);
    }
    public OrganizationResponse rejectOrganizationOnboarding(UUID applicationId, String reason) {
        return organizationService.rejectOnboarding(applicationId, reason);
    }

    public List<BankAccountApplicationResponse> getPendingEmployeeApplications() {
        return bankAccountApplicationService.getApplicationsPendingBankVerification();
    }
    public BankAccountApplicationResponse approveEmployeeApplication(UUID applicationId) {
        return bankAccountApplicationService.approveApplicationAndActivateEmployee(applicationId);
    }
    public BankAccountApplicationResponse rejectEmployeeApplication(UUID applicationId, String reason) {
        return bankAccountApplicationService.rejectByBank(applicationId, reason);
    }
    public List<OrganizationChangeRequestResponse> getPendingChangeRequests() {
        return changeRequestService.getPendingNameChangeRequests();
    }
    public OrganizationChangeRequestResponse approveChangeRequest(UUID requestId) {
        return changeRequestService.approveNameChangeRequest(requestId);
    }
    public OrganizationChangeRequestResponse rejectChangeRequest(UUID requestId, String reason) {
        return changeRequestService.rejectNameChangeRequest(requestId, reason);
    }
    public List<BankAccountUpdateResponse> getPendingBankUpdateRequests() {
        return bankAccountUpdateService.getPendingBankUpdateRequests();
    }
    public BankAccountUpdateResponse approveBankUpdateRequest(UUID requestId) {
        return bankAccountUpdateService.approveBankUpdateRequest(requestId);
    }
    public BankAccountUpdateResponse rejectBankUpdateRequest(UUID requestId, String reason) {
        return bankAccountUpdateService.rejectBankUpdateRequest(requestId, reason);
    }
}