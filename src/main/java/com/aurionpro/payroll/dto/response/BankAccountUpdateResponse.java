package com.aurionpro.payroll.dto.response;

import com.aurionpro.payroll.entity.WorkflowStatus;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class BankAccountUpdateResponse {
    private UUID requestId;
    private UUID employeeId;
    private String employeeName;
    private String proofDocumentUrl;
    private WorkflowStatus status;
    private OffsetDateTime requestedAt;
    private String rejectionReason;

}