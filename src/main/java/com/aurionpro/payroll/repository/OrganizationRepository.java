package com.aurionpro.payroll.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aurionpro.payroll.entity.Organization;
import com.aurionpro.payroll.entity.WorkflowStatus;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, UUID> {
    Optional<Organization> findByName(String name);
    List<Organization> findByVerificationStatusAndIdIn(WorkflowStatus verificationStatus, List<UUID> ids);
}