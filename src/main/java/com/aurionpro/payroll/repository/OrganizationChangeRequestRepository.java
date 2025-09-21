package com.aurionpro.payroll.repository;

import com.aurionpro.payroll.entity.OrganizationChangeRequest;
import com.aurionpro.payroll.entity.WorkflowStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface OrganizationChangeRequestRepository extends JpaRepository<OrganizationChangeRequest, UUID> {

    @Query("SELECT ocr FROM OrganizationChangeRequest ocr JOIN FETCH ocr.organization org WHERE ocr.status = :status AND org.id IN :orgIds")
    List<OrganizationChangeRequest> findByStatusAndOrganizationIdIn(WorkflowStatus status, List<UUID> orgIds);
}