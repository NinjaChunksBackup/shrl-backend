package com.aurionpro.payroll.dto.response;

import com.aurionpro.payroll.entity.WorkflowStatus;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class OrganizationChangeRequestResponse {
    private UUID requestId;
    private UUID organizationId;
    private String currentOrganizationName;
    private String newNameRequested;
    private WorkflowStatus status;
    private OffsetDateTime requestedAt;
    private String rejectionReason;
}