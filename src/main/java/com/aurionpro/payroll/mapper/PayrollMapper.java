package com.aurionpro.payroll.mapper;

import com.aurionpro.payroll.dto.response.DisbursementBatchResponse;
import com.aurionpro.payroll.dto.response.PayrollRunResponse;
import com.aurionpro.payroll.dto.response.SalaryHistoryDetailResponse;
import com.aurionpro.payroll.dto.response.SkippedEmployeeLogResponse;
import com.aurionpro.payroll.entity.PayrollRun;
import com.aurionpro.payroll.entity.SalaryDisbursementBatch;
import com.aurionpro.payroll.entity.SalaryDisbursementLineItem;
import com.aurionpro.payroll.entity.SkippedEmployeeLog;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.Collections;

@Mapper(componentModel = "spring")
public interface PayrollMapper {

    @Mapping(source = "id", target = "payrollRunId")
    @Mapping(source = "payrollMonth", target = "month")
    @Mapping(source = "payrollYear", target = "year")
    PayrollRunResponse toDto(PayrollRun entity);

    @AfterMapping
    default void afterMapPayrollRun(PayrollRun entity, @MappingTarget PayrollRunResponse dto) {
        if (entity.getBatches() != null) {
            dto.setTotalBatches(entity.getBatches().size());
            dto.setTotalEmployeesInRun(entity.getBatches().stream().mapToInt(b -> b.getLineItems() != null ? b.getLineItems().size() : 0).sum());
        } else {
            dto.setBatches(Collections.emptyList());
            dto.setTotalBatches(0);
            dto.setTotalEmployeesInRun(0);
        }
    }

    @Mapping(source = "id", target = "batchId")
    @Mapping(source = "payrollRun.id", target = "payrollRunId")
    @Mapping(source = "disbursementYear", target = "year")
    @Mapping(source = "disbursementMonth", target = "month")
    DisbursementBatchResponse toDto(SalaryDisbursementBatch entity);

    @AfterMapping
    default void afterMapDisbursementBatch(SalaryDisbursementBatch entity, @MappingTarget DisbursementBatchResponse dto) {
        if (entity.getLineItems() != null) {
            dto.setEmployeeCount(entity.getLineItems().size());
        } else {
            dto.setEmployeeCount(0);
        }
    }
    
    @Mapping(source = "employee.id", target = "employeeId")
    @Mapping(source = "employee.user.fullName", target = "employeeName")
    @Mapping(source = "netSalaryCalculated", target = "netSalary")
    DisbursementBatchResponse.DisbursementLineItemResponse toLineItemDto(SalaryDisbursementLineItem entity);

    @Mapping(source = "batch.id", target = "batchId")
    @Mapping(source = "batch.disbursementYear", target = "year")
    @Mapping(source = "batch.disbursementMonth", target = "month")
    @Mapping(source = "batch.processedAt", target = "processedAt")
    @Mapping(source = "netSalaryCalculated", target = "netSalaryPaid")
    @Mapping(source = "employee.salaryStructure.basicSalary", target = "basicSalary")
    @Mapping(source = "employee.salaryStructure.hra", target = "hra")
    @Mapping(source = "employee.salaryStructure.da", target = "da")
    @Mapping(source = "employee.salaryStructure.pfContributionEmployee", target = "pfContributionEmployee")
    @Mapping(source = "employee.salaryStructure.pfContributionEmployer", target = "pfContributionEmployer")
    @Mapping(source = "employee.salaryStructure.otherAllowances", target = "otherAllowances")
    SalaryHistoryDetailResponse toDto(SalaryDisbursementLineItem entity);

    SkippedEmployeeLogResponse toDto(SkippedEmployeeLog entity);
}