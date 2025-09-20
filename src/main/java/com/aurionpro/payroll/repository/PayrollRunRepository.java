package com.aurionpro.payroll.repository;

import com.aurionpro.payroll.entity.PayrollRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PayrollRunRepository extends JpaRepository<PayrollRun, UUID> {

    boolean existsByOrganizationIdAndPayrollMonthAndPayrollYear(UUID organizationId, int month, int year);

    List<PayrollRun> findByOrganizationIdOrderByPayrollYearDescPayrollMonthDesc(UUID organizationId);

    @Query("SELECT pr FROM PayrollRun pr " +
           "LEFT JOIN FETCH pr.batches b " +
           "LEFT JOIN FETCH b.lineItems li " +
           "WHERE pr.id = :payrollRunId AND pr.organizationId = :organizationId")
    Optional<PayrollRun> findByIdAndOrganizationIdWithDetails(UUID payrollRunId, UUID organizationId);

    @Query("SELECT pr FROM PayrollRun pr LEFT JOIN FETCH pr.batches WHERE pr.id = :payrollRunId")
    Optional<PayrollRun> findByIdWithBatches(UUID payrollRunId);
}