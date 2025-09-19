package com.aurionpro.payroll.dto.request;

import java.util.UUID;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrganizationAssignRequest {

    @NotNull(message = "Bank Admin user ID cannot be null")
    private UUID bankAdminUserId;
}