package com.aurionpro.payroll.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.aurionpro.payroll.entity.Concern;

public interface ConcernRepository extends JpaRepository<Concern, UUID> {

    List<Concern> findByEmployeeIdOrderByCreatedAtDesc(UUID employeeId);

    @Query("SELECT c FROM Concern c JOIN c.employee e WHERE e.organizationId = :organizationId ORDER BY c.createdAt DESC")
    List<Concern> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);
}