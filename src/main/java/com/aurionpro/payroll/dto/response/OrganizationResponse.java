package com.aurionpro.payroll.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;
import com.aurionpro.payroll.entity.WorkflowStatus;
import lombok.Data;

@Data
public class OrganizationResponse {
    private UUID id;
    private String name;
    private WorkflowStatus accountStatus;
    private WorkflowStatus verificationStatus;
    private OffsetDateTime createdAt;
}