package com.aurionpro.payroll.controller;

import com.aurionpro.payroll.dto.request.BankAdminCreateRequest;
import com.aurionpro.payroll.dto.request.OrganizationAssignRequest;
import com.aurionpro.payroll.dto.request.OrganizationCreateAndProvisionRequest;
import com.aurionpro.payroll.dto.request.OrganizationUpdateRequest;
import com.aurionpro.payroll.dto.response.BankAdminAssignmentResponse;
import com.aurionpro.payroll.dto.response.OrganizationResponse;
import com.aurionpro.payroll.dto.response.UserResponse;
import com.aurionpro.payroll.service.OrganizationService;
import com.aurionpro.payroll.service.SuperAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/super-admin")
@RequiredArgsConstructor
@Tag(name = "Super Admin Controller", description = "Endpoints for the Super Admin to provision and manage the entire system.")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class SuperAdminController {

    private final SuperAdminService superAdminService;
    private final OrganizationService organizationService;

    @PostMapping("/bank-admins")
    @Operation(summary = "Create a new Bank Admin user")
    public ResponseEntity<UserResponse> createBankAdmin(@Valid @RequestBody BankAdminCreateRequest request) {
        UserResponse bankAdminResponse = superAdminService.createBankAdmin(request);
        return new ResponseEntity<>(bankAdminResponse, HttpStatus.CREATED);
    }

    @DeleteMapping("/bank-admins/{bankAdminUserId}")
    @Operation(summary = "Disable a Bank Admin's account (Soft Delete)")
    public ResponseEntity<Void> disableBankAdmin(@PathVariable UUID bankAdminUserId) {
        superAdminService.disableBankAdmin(bankAdminUserId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/organizations", consumes = "application/json")
    @Operation(summary = "Create an Organization and its primary Admin")
    public ResponseEntity<OrganizationResponse> createOrganization(@Valid @RequestBody OrganizationCreateAndProvisionRequest request) {
        OrganizationResponse newOrgResponse = superAdminService.createAndProvisionOrganization(request);
        return new ResponseEntity<>(newOrgResponse, HttpStatus.CREATED);
    }
    
    @GetMapping("/organizations")
    @Operation(summary = "Get all organizations in the system")
    public ResponseEntity<List<OrganizationResponse>> getAllOrganizations() {
        return ResponseEntity.ok(organizationService.getAllOrganizations());
    }

    @GetMapping("/organizations/{orgId}")
    @Operation(summary = "Get any organization by its ID")
    public ResponseEntity<OrganizationResponse> getOrganizationById(@PathVariable UUID orgId) {
        return ResponseEntity.ok(organizationService.getOrganizationById(orgId));
    }
    
    @PutMapping("/organizations/{orgId}")
    @Operation(summary = "Update an organization's details (e.g., name)")
    public ResponseEntity<OrganizationResponse> updateOrganization(@PathVariable UUID orgId, @Valid @RequestBody OrganizationUpdateRequest request) {
        return ResponseEntity.ok(organizationService.updateOrganization(orgId, request));
    }

    @DeleteMapping("/organizations/{orgId}")
    @Operation(summary = "Disable an organization's account (Soft Delete)")
    public ResponseEntity<Void> disableOrganization(@PathVariable UUID orgId) {
        organizationService.disableOrganization(orgId);
        return ResponseEntity.noContent().build();
    }
    
    @DeleteMapping("/organization-admins/{orgAdminUserId}")
    @Operation(summary = "Disable an Organization Admin's account (Soft Delete)")
    public ResponseEntity<Void> disableOrganizationAdmin(@PathVariable UUID orgAdminUserId) {
        superAdminService.disableOrganizationAdmin(orgAdminUserId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/organizations/{orgId}/assign-bank-admin")
    @Operation(summary = "Assign an organization to a Bank Admin")
    public ResponseEntity<BankAdminAssignmentResponse> assignOrganizationToBankAdmin(@PathVariable UUID orgId, @Valid @RequestBody OrganizationAssignRequest request) {
        BankAdminAssignmentResponse assignment = organizationService.assignOrganizationToBankAdmin(orgId, request.getBankAdminUserId());
        return ResponseEntity.ok(assignment);
    }
    
    @DeleteMapping("/organizations/{orgId}/bank-admins/{bankAdminUserId}")
    @Operation(summary = "Unassign a Bank Admin from an organization")
    public ResponseEntity<Void> unassignBankAdmin(@PathVariable UUID orgId, @PathVariable UUID bankAdminUserId) {
        organizationService.unassignBankAdminFromOrganization(orgId, bankAdminUserId);
        return ResponseEntity.noContent().build();
    }
}