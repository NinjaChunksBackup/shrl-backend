package com.aurionpro.payroll.controller;

import com.aurionpro.payroll.dto.request.BankAccountUpdateRequest;
import com.aurionpro.payroll.dto.request.ConcernCreateRequest;
import com.aurionpro.payroll.dto.response.*;
import com.aurionpro.payroll.service.BankAccountApplicationService;
import com.aurionpro.payroll.service.ConcernService;
import com.aurionpro.payroll.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/me")
@RequiredArgsConstructor
@Tag(name = "Employee Self-Service Controller", description = "Endpoints for an authenticated employee to manage their own data.")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('EMPLOYEE')")
public class EmployeeSelfServiceController {

    private final EmployeeService employeeService;
    private final ConcernService concernService;
    private final BankAccountApplicationService bankAccountApplicationService;

    @GetMapping("/profile")
    @Operation(summary = "Get my profile")
    public ResponseEntity<EmployeeResponse> getMyProfile() {
        return ResponseEntity.ok(employeeService.getMyProfile());
    }

    @GetMapping("/salary-history")
    @Operation(summary = "Get my salary history")
    public ResponseEntity<List<SalaryHistoryDetailResponse>> getMySalaryHistory() {
        return ResponseEntity.ok(employeeService.getMySalaryHistory());
    }

    @PostMapping(value = "/bank-account-application", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    @Operation(summary = "Initiate my bank account application")
    public ResponseEntity<BankAccountApplicationResponse> initiateBankAccountApplication(@RequestParam("kycDocument") MultipartFile kycDocument) throws IOException {
        return new ResponseEntity<>(bankAccountApplicationService.initiateApplication(kycDocument), HttpStatus.CREATED);
    }

    @PostMapping(value = "/bank-account-update-requests", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    @Operation(summary = "Request an update to my bank account details")
    public ResponseEntity<BankAccountUpdateResponse> requestBankAccountUpdate(
            @Valid @RequestPart("updateData") BankAccountUpdateRequest updateRequest,
            @RequestPart("proofDocument") MultipartFile proofDocument) throws IOException {
        
        return new ResponseEntity<>(employeeService.requestBankAccountUpdate(updateRequest, proofDocument), HttpStatus.CREATED);
    }

    @PostMapping(value = "/concerns", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    @Operation(summary = "Raise a new concern")
    public ResponseEntity<ConcernResponse> raiseConcern(
            @Valid @RequestPart("concernData") ConcernCreateRequest request,
            @RequestPart(value = "attachment", required = false) MultipartFile attachment) throws IOException {
        
        return new ResponseEntity<>(concernService.createConcern(request, attachment), HttpStatus.CREATED);
    }

    @GetMapping("/concerns")
    @Operation(summary = "Get my submitted concerns")
    public ResponseEntity<List<ConcernResponse>> getMyConcerns() {
        return ResponseEntity.ok(concernService.getMyConcerns());
    }
}