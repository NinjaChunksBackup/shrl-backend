package com.aurionpro.payroll.dto.response;

import com.aurionpro.payroll.entity.WorkflowStatus;
import lombok.Data;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class SalaryHistoryDetailResponse {
    private UUID batchId;
    private int year;
    private int month;
    private WorkflowStatus status;
    private OffsetDateTime processedAt;
    private BigDecimal basicSalary;
    private BigDecimal hra;
    private BigDecimal da;
    private BigDecimal pfContributionEmployee;
    private BigDecimal pfContributionEmployer;
    private BigDecimal otherAllowances;
    private BigDecimal netSalaryPaid;
}