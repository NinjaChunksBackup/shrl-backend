package com.aurionpro.payroll.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;
import com.aurionpro.payroll.entity.WorkflowStatus;
import lombok.Data;

@Data
public class BankAccountApplicationResponse {
    private UUID applicationId;
    private UUID employeeId;
    private String employeeName;
    private String kycDocumentUrl;
    private WorkflowStatus status;
    private OffsetDateTime submittedAt;

}