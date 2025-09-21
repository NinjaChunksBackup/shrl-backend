package com.aurionpro.payroll.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.aurionpro.payroll.entity.BankAccountApplication;
import com.aurionpro.payroll.entity.WorkflowStatus;

public interface BankAccountApplicationRepository extends JpaRepository<BankAccountApplication, UUID> {
    Optional<BankAccountApplication> findByEmployeeId(UUID employeeId);
    @Query("SELECT baa FROM BankAccountApplication baa JOIN FETCH baa.employee e WHERE baa.status = :status AND e.organizationId IN :orgIds")
    List<BankAccountApplication> findByStatusAndOrganizationIdIn(WorkflowStatus status, List<UUID> orgIds);
}