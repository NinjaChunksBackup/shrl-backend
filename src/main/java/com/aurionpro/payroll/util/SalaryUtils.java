package com.aurionpro.payroll.util;

import com.aurionpro.payroll.entity.SalaryStructure;
import java.math.BigDecimal;

public final class SalaryUtils {

    private SalaryUtils() {}
    public static BigDecimal calculateNetSalary(SalaryStructure structure) {
        if (structure == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal grossSalary = structure.getBasicSalary()
                                        .add(structure.getHra())
                                        .add(structure.getDa())
                                        .add(structure.getOtherAllowances());
        BigDecimal totalDeductions = structure.getPfContributionEmployee();
        BigDecimal netSalary = grossSalary.subtract(totalDeductions);
        return netSalary.max(BigDecimal.ZERO);
    }
}