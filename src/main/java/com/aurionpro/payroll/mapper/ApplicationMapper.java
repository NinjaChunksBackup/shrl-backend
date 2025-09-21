package com.aurionpro.payroll.mapper;

import com.aurionpro.payroll.dto.response.BankAccountApplicationResponse;
import com.aurionpro.payroll.dto.response.BankAccountUpdateResponse;
import com.aurionpro.payroll.dto.response.OrganizationChangeRequestResponse;
import com.aurionpro.payroll.dto.response.OrganizationOnboardingAppResponse;
import com.aurionpro.payroll.entity.BankAccountApplication;
import com.aurionpro.payroll.entity.BankAccountUpdateRequest;
import com.aurionpro.payroll.entity.OrganizationChangeRequest;
import com.aurionpro.payroll.entity.OrganizationOnboardingApplication;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ApplicationMapper {

    @Mapping(source = "id", target = "applicationId")
    @Mapping(source = "employee.id", target = "employeeId")
    @Mapping(source = "employee.user.fullName", target = "employeeName")
    BankAccountApplicationResponse toDto(BankAccountApplication entity);

    @Mapping(source = "id", target = "requestId")
    @Mapping(source = "employee.id", target = "employeeId")
    @Mapping(source = "employee.user.fullName", target = "employeeName")
    BankAccountUpdateResponse toDto(BankAccountUpdateRequest entity);

    @Mapping(source = "id", target = "requestId")
    @Mapping(source = "organization.id", target = "organizationId")
    @Mapping(source = "organization.name", target = "currentOrganizationName")
    @Mapping(source = "newName", target = "newNameRequested")
    OrganizationChangeRequestResponse toDto(OrganizationChangeRequest entity);

    @Mapping(source = "id", target = "applicationId")
    @Mapping(source = "organization.id", target = "organizationId")
    @Mapping(source = "organization.name", target = "organizationName")
    OrganizationOnboardingAppResponse toDto(OrganizationOnboardingApplication entity);
}