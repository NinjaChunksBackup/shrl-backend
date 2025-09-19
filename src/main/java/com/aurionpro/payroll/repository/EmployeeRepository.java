package com.aurionpro.payroll.repository;

import com.aurionpro.payroll.entity.Employee;
import com.aurionpro.payroll.entity.WorkflowStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, UUID>, JpaSpecificationExecutor<Employee> {
    
    Optional<Employee> findByUserId(UUID userId);

    @Query("SELECT e FROM Employee e JOIN FETCH e.user WHERE e.user.id = :userId")
    Optional<Employee> findByUserIdWithUser(UUID userId);

    @Query("SELECT e FROM Employee e JOIN FETCH e.user LEFT JOIN FETCH e.salaryStructure WHERE e.organizationId = :organizationId")
    List<Employee> findAllByOrganizationIdWithDetails(UUID organizationId);
    
    @Query("SELECT e FROM Employee e JOIN FETCH e.user LEFT JOIN FETCH e.salaryStructure WHERE e.id = :employeeId AND e.organizationId = :organizationId")
    Optional<Employee> findByIdAndOrganizationIdWithDetails(UUID employeeId, UUID organizationId);

    @Query("SELECT e FROM Employee e JOIN FETCH e.user JOIN FETCH e.salaryStructure " +
           "WHERE e.organizationId = :organizationId " +
           "AND e.accountStatus = :accountStatus " +
           "AND e.bankAccountStatus = :bankAccountStatus")
    List<Employee> findAllEligibleForDisbursement(UUID organizationId, WorkflowStatus accountStatus, WorkflowStatus bankAccountStatus);

    @Query(value = "SELECT e FROM Employee e JOIN FETCH e.user JOIN FETCH e.salaryStructure " +
           "WHERE e.organizationId = :organizationId " +
           "AND e.accountStatus = :accountStatus " +
           "AND e.bankAccountStatus = :bankAccountStatus",
           countQuery = "SELECT count(e) FROM Employee e " +
           "WHERE e.organizationId = :organizationId " +
           "AND e.accountStatus = :accountStatus " +
           "AND e.bankAccountStatus = :bankAccountStatus")
    Page<Employee> findPageOfEligibleForDisbursement(UUID organizationId, WorkflowStatus accountStatus, WorkflowStatus bankAccountStatus, Pageable pageable);
}