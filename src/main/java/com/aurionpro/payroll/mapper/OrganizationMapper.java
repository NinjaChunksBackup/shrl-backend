package com.aurionpro.payroll.mapper;

import com.aurionpro.payroll.dto.response.BankAdminAssignmentResponse;
import com.aurionpro.payroll.dto.response.OrganizationResponse;
import com.aurionpro.payroll.entity.BankAdminOrganizationAssignment;
import com.aurionpro.payroll.entity.Organization;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrganizationMapper {

    OrganizationResponse toDto(Organization entity);

    @Mapping(source = "id.userId", target = "bankAdminUserId")
    @Mapping(source = "id.organizationId", target = "organizationId")
    BankAdminAssignmentResponse toDto(BankAdminOrganizationAssignment entity);
}