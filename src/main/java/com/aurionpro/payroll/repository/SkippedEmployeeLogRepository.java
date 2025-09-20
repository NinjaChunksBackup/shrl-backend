package com.aurionpro.payroll.repository;

import com.aurionpro.payroll.entity.SkippedEmployeeLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface SkippedEmployeeLogRepository extends JpaRepository<SkippedEmployeeLog, UUID> {
}