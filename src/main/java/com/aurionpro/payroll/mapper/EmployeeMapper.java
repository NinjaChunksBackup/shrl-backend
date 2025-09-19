package com.aurionpro.payroll.mapper;

import com.aurionpro.payroll.dto.response.EmployeeResponse;
import com.aurionpro.payroll.dto.response.SalaryStructureResponse;
import com.aurionpro.payroll.entity.Employee;
import com.aurionpro.payroll.entity.SalaryStructure;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {

    @Mapping(source = "user.fullName", target = "fullName")
    @Mapping(source = "user.email", target = "email")
    EmployeeResponse toDto(Employee entity);

    SalaryStructureResponse toDto(SalaryStructure entity);
}