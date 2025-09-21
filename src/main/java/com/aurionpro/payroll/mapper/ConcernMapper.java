package com.aurionpro.payroll.mapper;

import com.aurionpro.payroll.dto.response.ConcernResponse;
import com.aurionpro.payroll.entity.Concern;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ConcernMapper {

    @Mapping(source = "employee.id", target = "employeeId")
    ConcernResponse toDto(Concern entity);
}