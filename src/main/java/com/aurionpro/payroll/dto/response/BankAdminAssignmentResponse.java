package com.aurionpro.payroll.dto.response;

import java.util.UUID;
import lombok.Data;

@Data
public class BankAdminAssignmentResponse {
    private UUID bankAdminUserId;
    private UUID organizationId;
    
}