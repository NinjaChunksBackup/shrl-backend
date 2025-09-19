package com.aurionpro.payroll.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import com.aurionpro.payroll.entity.BankAdminOrganizationAssignment;
import com.aurionpro.payroll.entity.BankAdminOrganizationAssignmentId;

public interface BankAdminOrganizationAssignmentRepository extends JpaRepository<BankAdminOrganizationAssignment, BankAdminOrganizationAssignmentId> {
    List<BankAdminOrganizationAssignment> findByUserId(UUID userId);
    long countByOrganizationId(UUID organizationId);
}