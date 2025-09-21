package com.aurionpro.payroll.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;
import com.aurionpro.payroll.entity.WorkflowStatus;
import lombok.Data;

@Data
public class OrganizationOnboardingAppResponse {
    private UUID applicationId;
    private UUID organizationId;
    private String organizationName;
    private String verificationDocumentUrl;
    private WorkflowStatus status;
    private UUID submittedByUserId;
    private OffsetDateTime submittedAt;
}