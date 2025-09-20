package com.aurionpro.payroll.dto.response;

import com.aurionpro.payroll.entity.WorkflowStatus;
import lombok.Data;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class PayrollRunResponse {
    private UUID payrollRunId;
    private int month;
    private int year;
    private WorkflowStatus status;
    private int totalBatches;
    private int totalEmployeesInRun;
    private OffsetDateTime initiatedAt;
    private List<DisbursementBatchResponse> batches;
}