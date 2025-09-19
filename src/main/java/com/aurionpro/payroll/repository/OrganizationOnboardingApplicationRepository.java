package com.aurionpro.payroll.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.aurionpro.payroll.entity.OrganizationOnboardingApplication;
import com.aurionpro.payroll.entity.WorkflowStatus;

public interface OrganizationOnboardingApplicationRepository extends JpaRepository<OrganizationOnboardingApplication, UUID> {

    Optional<OrganizationOnboardingApplication> findByOrganizationId(UUID organizationId);

    @Query("SELECT app FROM OrganizationOnboardingApplication app JOIN FETCH app.organization WHERE app.status = :status AND app.organization.id IN :orgIds")
    List<OrganizationOnboardingApplication> findByStatusAndOrganizationIdIn(WorkflowStatus status, List<UUID> orgIds);
}