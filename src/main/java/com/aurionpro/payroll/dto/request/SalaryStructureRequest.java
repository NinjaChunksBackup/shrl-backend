package com.aurionpro.payroll.dto.request;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SalaryStructureRequest {

    @NotNull(message = "Basic salary is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Basic salary must be greater than 0")
    private BigDecimal basicSalary;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal hra;
    
    @NotNull
    @DecimalMin("0.0")
    private BigDecimal da;
    
    @NotNull
    @DecimalMin("0.0")
    private BigDecimal pfContributionEmployee;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal pfContributionEmployer;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal otherAllowances;
}