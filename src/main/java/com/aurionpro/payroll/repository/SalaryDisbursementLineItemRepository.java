package com.aurionpro.payroll.repository;

import com.aurionpro.payroll.entity.SalaryDisbursementLineItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface SalaryDisbursementLineItemRepository extends JpaRepository<SalaryDisbursementLineItem, UUID> {
    @Query("SELECT sli FROM SalaryDisbursementLineItem sli " +
           "JOIN FETCH sli.batch b " +
           "JOIN FETCH sli.employee e " +
           "LEFT JOIN FETCH e.salaryStructure " +
           "WHERE e.id = :employeeId " +
           "ORDER BY b.disbursementYear DESC, b.disbursementMonth DESC")
    List<SalaryDisbursementLineItem> findByEmployeeIdWithDetailsOrderByDateDesc(UUID employeeId);
}