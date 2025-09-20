package com.aurionpro.payroll.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import com.aurionpro.payroll.entity.WorkflowStatus;
import lombok.Data;

@Data
public class DisbursementBatchResponse {
    private UUID batchId;
    private UUID payrollRunId;
    private int year;
    private int month;
    private BigDecimal totalAmount;
    private WorkflowStatus status;
    private int employeeCount;
    private OffsetDateTime createdAt;
    private List<DisbursementLineItemResponse> lineItems;

    @Data
    public static class DisbursementLineItemResponse {
        private UUID employeeId;
        private String employeeName;
        private BigDecimal netSalary;
    }
}