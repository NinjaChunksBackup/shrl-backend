package com.aurionpro.payroll.controller;

import com.aurionpro.payroll.dto.request.*;
import com.aurionpro.payroll.dto.response.*;
import com.aurionpro.payroll.service.OrganizationMgmtFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organization")
@RequiredArgsConstructor
@Tag(name = "Org Admin: Management Controller", description = "Endpoints for an Org Admin to manage their organization, employees, payroll, and concerns.")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ORGANIZATION_ADMIN')")
public class OrganizationMgmtController {


    private final OrganizationMgmtFacade organizationMgmtFacade;
    @PostMapping("/employees")
    @Operation(summary = "Create a new employee record")
    public ResponseEntity<EmployeeResponse> createEmployee(@Valid @RequestBody EmployeeCreateRequest createRequest) {
        return new ResponseEntity<>(organizationMgmtFacade.createEmployee(createRequest), HttpStatus.CREATED);
    }

    @GetMapping("/employees")
    @Operation(summary = "Get all employees for the organization")
    public ResponseEntity<List<EmployeeResponse>> getEmployeesForCurrentOrganization() {
        return ResponseEntity.ok(organizationMgmtFacade.getEmployeesForCurrentOrganization());
    }

    @GetMapping("/employees/{employeeId}")
    @Operation(summary = "Get a single employee by ID")
    public ResponseEntity<EmployeeResponse> getEmployeeByIdForCurrentOrganization(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(organizationMgmtFacade.getEmployeeByIdForCurrentOrganization(employeeId));
    }

    @PutMapping("/employees/{employeeId}")
    @Operation(summary = "Update an employee's details")
    public ResponseEntity<EmployeeResponse> updateEmployeeDetails(@PathVariable UUID employeeId, @Valid @RequestBody EmployeeUpdateRequest updateRequest) {
        return ResponseEntity.ok(organizationMgmtFacade.updateEmployeeDetails(employeeId, updateRequest));
    }

    @PutMapping("/employees/{employeeId}/salary")
    @Operation(summary = "Set or update an employee's salary structure")
    public ResponseEntity<SalaryStructureResponse> updateEmployeeSalary(@PathVariable UUID employeeId, @Valid @RequestBody SalaryStructureRequest salaryRequest) {
        return ResponseEntity.ok(organizationMgmtFacade.updateEmployeeSalaryStructure(employeeId, salaryRequest));
    }

    @DeleteMapping("/employees/{employeeId}")
    @Operation(summary = "Disable an employee's account (Soft Delete)")
    public ResponseEntity<Void> disableEmployee(@PathVariable UUID employeeId) {
        organizationMgmtFacade.disableEmployee(employeeId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/concerns")
    @Operation(summary = "Get all concerns for the organization")
    public ResponseEntity<List<ConcernResponse>> getConcernsForOrganization() {
        return ResponseEntity.ok(organizationMgmtFacade.getConcernsForOrganization());
    }

    @PutMapping("/concerns/{concernId}/resolve")
    @Operation(summary = "Resolve an employee's concern")
    public ResponseEntity<ConcernResponse> resolveConcern(@PathVariable UUID concernId, @Valid @RequestBody ConcernResolveRequest request) {
        return ResponseEntity.ok(organizationMgmtFacade.resolveConcern(concernId, request.getResolutionNotes()));
    }

    @GetMapping("/payroll-runs")
    @Operation(summary = "Get all past payroll runs for the organization")
    public ResponseEntity<List<PayrollRunResponse>> getMyPayrollRuns() {
        return ResponseEntity.ok(organizationMgmtFacade.getMyPayrollRuns());
    }

    @GetMapping("/payroll-runs/{payrollRunId}")
    @Operation(summary = "Get the full details of a specific payroll run")
    public ResponseEntity<PayrollRunResponse> getPayrollRunDetails(@PathVariable UUID payrollRunId) {
        return ResponseEntity.ok(organizationMgmtFacade.getPayrollRunDetails(payrollRunId));
    }

    @PostMapping(value = "/verification-document", consumes = {"multipart/form-data"})
    @Operation(summary = "Upload my organization's verification document")
    public ResponseEntity<OrganizationResponse> uploadVerificationDocument(@RequestParam("document") MultipartFile document) throws IOException {
        return ResponseEntity.ok(organizationMgmtFacade.addVerificationDocument(document));
    }

    @PostMapping("/name-change-requests")
    @Operation(summary = "Request a change to the organization's name")
    public ResponseEntity<OrganizationChangeRequestResponse> requestNameChange(@Valid @RequestBody OrganizationNameChangeRequest request) {
        return new ResponseEntity<>(organizationMgmtFacade.requestNameChange(request), HttpStatus.CREATED);
    }

    @GetMapping("/bank-account-applications/pending-review")
    @Operation(summary = "Get pending bank account applications from my employees")
    public ResponseEntity<List<BankAccountApplicationResponse>> getPendingEmployeeBankApplications() {
        return ResponseEntity.ok(organizationMgmtFacade.getPendingEmployeeBankApplications());
    }

    @PutMapping("/bank-account-applications/{applicationId}/approve-for-bank")
    @Operation(summary = "Approve an employee's application for bank submission")
    public ResponseEntity<BankAccountApplicationResponse> approveForBankSubmission(@PathVariable UUID applicationId) {
        return ResponseEntity.ok(organizationMgmtFacade.approveForBankSubmission(applicationId));
    }

    @PutMapping("/bank-account-applications/{applicationId}/reject")
    @Operation(summary = "Reject an employee's bank account application")
    public ResponseEntity<BankAccountApplicationResponse> rejectAtOrgLevel(@PathVariable UUID applicationId, @Valid @RequestBody ConcernResolveRequest request) {
        return ResponseEntity.ok(organizationMgmtFacade.rejectAtOrgLevel(applicationId, request.getResolutionNotes()));
    }
}