package com.aurionpro.payroll.dto.response;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class SalaryStructureResponse {
    private BigDecimal basicSalary;
    private BigDecimal hra;
    private BigDecimal da;
    private BigDecimal pfContributionEmployee;
    private BigDecimal pfContributionEmployer;
    private BigDecimal otherAllowances;
}