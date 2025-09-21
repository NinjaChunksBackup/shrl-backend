package com.aurionpro.payroll.service;

import com.aurionpro.payroll.dto.request.*;
import com.aurionpro.payroll.dto.response.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrganizationMgmtFacade {

    private final EmployeeService employeeService;
    private final ConcernService concernService;
    private final DisbursementService disbursementService;
    private final OrganizationService organizationService;
    private final OrganizationChangeRequestService changeRequestService;
    private final BankAccountApplicationService bankAccountApplicationService;

    public EmployeeResponse createEmployee(EmployeeCreateRequest request) {
        return employeeService.createEmployee(request);
    }
    public List<EmployeeResponse> getEmployeesForCurrentOrganization() {
        return employeeService.getEmployeesForCurrentOrganization();
    }
    public EmployeeResponse getEmployeeByIdForCurrentOrganization(UUID employeeId) {
        return employeeService.getEmployeeByIdForCurrentOrganization(employeeId);
    }
    public EmployeeResponse updateEmployeeDetails(UUID employeeId, EmployeeUpdateRequest request) {
        return employeeService.updateEmployeeDetails(employeeId, request);
    }
    public SalaryStructureResponse updateEmployeeSalaryStructure(UUID employeeId, SalaryStructureRequest request) {
        return employeeService.updateEmployeeSalaryStructure(employeeId, request);
    }
    public void disableEmployee(UUID employeeId) {
        employeeService.disableEmployee(employeeId);
    }

    public List<ConcernResponse> getConcernsForOrganization() {
        return concernService.getConcernsForMyOrganization();
    }
    public ConcernResponse resolveConcern(UUID concernId, String resolutionNotes) {
        return concernService.resolveConcern(concernId, resolutionNotes);
    }

    public List<PayrollRunResponse> getMyPayrollRuns() {
        return disbursementService.getPayrollRunsForMyOrganization();
    }
    public PayrollRunResponse getPayrollRunDetails(UUID payrollRunId) {
        return disbursementService.getPayrollRunDetails(payrollRunId);
    }

    public OrganizationResponse addVerificationDocument(MultipartFile document) throws IOException {
        return organizationService.addVerificationDocument(document);
    }
    public OrganizationChangeRequestResponse requestNameChange(OrganizationNameChangeRequest request) {
        return changeRequestService.requestNameChange(request);
    }
    public List<BankAccountApplicationResponse> getPendingEmployeeBankApplications() {
        return bankAccountApplicationService.getApplicationsPendingOrgApproval();
    }
    public BankAccountApplicationResponse approveForBankSubmission(UUID applicationId) {
        return bankAccountApplicationService.approveForBankSubmission(applicationId);
    }
    public BankAccountApplicationResponse rejectAtOrgLevel(UUID applicationId, String resolutionNotes) {
        return bankAccountApplicationService.rejectAtOrgLevel(applicationId, resolutionNotes);
    }
}