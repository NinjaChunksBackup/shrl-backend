package com.aurionpro.payroll.dto.response;

import com.aurionpro.payroll.entity.WorkflowStatus;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class ConcernResponse {
    private UUID id;
    private UUID employeeId;
    private String subject;
    private String description;
    private String attachmentUrl;
    private WorkflowStatus status;
    private OffsetDateTime createdAt;
    private UUID resolvedByUserId;
    private OffsetDateTime resolvedAt;
    private String resolutionNotes;
}