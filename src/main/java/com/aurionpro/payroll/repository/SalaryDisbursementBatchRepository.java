package com.aurionpro.payroll.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.aurionpro.payroll.entity.SalaryDisbursementBatch;
import com.aurionpro.payroll.entity.WorkflowStatus;

public interface SalaryDisbursementBatchRepository extends JpaRepository<SalaryDisbursementBatch, UUID> {
    
    @Query("SELECT b FROM SalaryDisbursementBatch b JOIN FETCH b.lineItems WHERE b.status = :status AND b.organizationId IN :orgIds")
    List<SalaryDisbursementBatch> findByStatusAndOrganizationIdInWithLineItems(WorkflowStatus status, List<UUID> orgIds);

    List<SalaryDisbursementBatch> findByPayrollRunId(UUID payrollRunId);
}