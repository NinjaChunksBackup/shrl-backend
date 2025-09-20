package com.aurionpro.payroll.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aurionpro.payroll.dto.request.DisbursementInitiateRequest;
import com.aurionpro.payroll.dto.response.PayrollInitiationResponse;
import com.aurionpro.payroll.service.DisbursementService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/disbursements/batches")
@RequiredArgsConstructor
@Tag(name = "Disbursement Controller", description = "Endpoints for creating and managing salary disbursement batches.")
@SecurityRequirement(name = "bearerAuth")
public class DisbursementController {
    
    private final DisbursementService disbursementService;

    @PostMapping
    @PreAuthorize("hasRole('ORGANIZATION_ADMIN')")
    @Operation(summary = "Initiate a monthly salary payroll run",
               description = "Creates a new payroll run for all eligible employees. Returns the created payroll run and a list of any employees that were skipped due to ineligibility.",
               responses = {
                   @ApiResponse(responseCode = "201", description = "Payroll run initiated successfully",
                                content = @Content(mediaType = "application/json",
                                schema = @Schema(implementation = PayrollInitiationResponse.class))),
                   @ApiResponse(responseCode = "400", description = "Invalid request (e.g., no eligible employees, insufficient funds)"),
                   @ApiResponse(responseCode = "403", description = "Forbidden - User is not an Organization Admin")
               })
    public ResponseEntity<PayrollInitiationResponse> initiateDisbursement(@Valid @RequestBody DisbursementInitiateRequest request) {
        PayrollInitiationResponse result = disbursementService.initiateDisbursement(request);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }
}