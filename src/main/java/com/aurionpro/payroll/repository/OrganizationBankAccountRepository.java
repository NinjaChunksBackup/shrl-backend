package com.aurionpro.payroll.repository;

import com.aurionpro.payroll.entity.OrganizationBankAccount;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface OrganizationBankAccountRepository extends JpaRepository<OrganizationBankAccount, UUID> {
    
    Optional<OrganizationBankAccount> findByOrganizationId(UUID organizationId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT oba FROM OrganizationBankAccount oba WHERE oba.organization.id = :organizationId")
    Optional<OrganizationBankAccount> findByOrganizationIdWithPessimisticLock(UUID organizationId);
}