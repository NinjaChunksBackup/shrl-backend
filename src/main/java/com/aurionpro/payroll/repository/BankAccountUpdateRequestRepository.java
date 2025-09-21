package com.aurionpro.payroll.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.aurionpro.payroll.entity.BankAccountUpdateRequest;
import com.aurionpro.payroll.entity.WorkflowStatus;

public interface BankAccountUpdateRequestRepository extends JpaRepository<BankAccountUpdateRequest, UUID> {
    @Query("SELECT r FROM BankAccountUpdateRequest r JOIN r.employee e WHERE r.id = :requestId AND e.organizationId = :organizationId")
    Optional<BankAccountUpdateRequest> findByIdAndOrganizationId(UUID requestId, UUID organizationId);

    @Query("SELECT bur FROM BankAccountUpdateRequest bur JOIN bur.employee e WHERE bur.status = :status AND e.organizationId IN :orgIds")
    List<BankAccountUpdateRequest> findAllByStatusAndOrganizationIdIn(WorkflowStatus status, List<UUID> orgIds);
}