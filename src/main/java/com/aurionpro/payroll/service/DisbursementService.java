package com.aurionpro.payroll.service;

import com.aurionpro.payroll.config.PayrollProperties;
import com.aurionpro.payroll.dto.request.DisbursementInitiateRequest;
import com.aurionpro.payroll.dto.response.DisbursementBatchResponse;
import com.aurionpro.payroll.dto.response.PayrollInitiationResponse;
import com.aurionpro.payroll.dto.response.PayrollRunResponse;
import com.aurionpro.payroll.dto.response.SkippedEmployeeLogResponse;
import com.aurionpro.payroll.entity.*;
import com.aurionpro.payroll.exception.InvalidStateException;
import com.aurionpro.payroll.exception.PayrollProcessException;
import com.aurionpro.payroll.mapper.PayrollMapper;
import com.aurionpro.payroll.repository.*;
import com.aurionpro.payroll.security.SecurityUtils;
import com.aurionpro.payroll.util.SalaryUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DisbursementService {

    private static final int DATABASE_PAGE_SIZE = 100;

    private final SalaryDisbursementBatchRepository batchRepository;
    private final EmployeeRepository employeeRepository;
    private final BankAdminOrganizationAssignmentRepository assignmentRepository;
    private final PayrollRunRepository payrollRunRepository;
    private final OrganizationBankAccountRepository bankAccountRepository;
    private final OrganizationRepository organizationRepository;
    private final PayrollProperties payrollProperties;
    private final PayrollMapper payrollMapper;

    @Transactional
    public PayrollInitiationResponse initiateDisbursement(DisbursementInitiateRequest request) {
        UUID organizationId = getCurrentUsersOrganizationId();
        UUID orgAdminId = SecurityUtils.getCurrentUserId();

        Organization organization = organizationRepository.findById(organizationId)
            .orElseThrow(() -> new EntityNotFoundException("Organization not found for the current user."));

        if (organization.getAccountStatus() != WorkflowStatus.ACTIVE) {
            throw new PayrollProcessException("Organization account is not active. Please complete onboarding. Payroll run aborted.");
        }
        if (payrollRunRepository.existsByOrganizationIdAndPayrollMonthAndPayrollYear(organizationId, request.getMonth(), request.getYear())) {
            throw new PayrollProcessException("A payroll run for this month and year has already been initiated.");
        }

        PayrollRun payrollRun = new PayrollRun();
        payrollRun.setOrganizationId(organization.getId());
        payrollRun.setPayrollMonth(request.getMonth());
        payrollRun.setPayrollYear(request.getYear());
        payrollRun.setStatus(WorkflowStatus.PROCESSING);
        payrollRun.setInitiatedByUserId(orgAdminId);
        PayrollRun savedPayrollRun = payrollRunRepository.save(payrollRun);

        List<SalaryDisbursementBatch> createdBatches = new ArrayList<>();
        Pageable pageRequest = PageRequest.of(0, DATABASE_PAGE_SIZE);
        Page<Employee> employeePage;

        do {
            employeePage = employeeRepository.findPageOfEligibleForDisbursement(
                organizationId, WorkflowStatus.ACTIVE, WorkflowStatus.VERIFIED, pageRequest
            );

            if (!employeePage.isEmpty()) {
                createdBatches.addAll(createBatchesFromEmployeeList(employeePage.getContent(), savedPayrollRun));
            }

            pageRequest = employeePage.nextPageable();

        } while (employeePage.hasNext());

        if (createdBatches.isEmpty()) {
            throw new PayrollProcessException("No eligible employees found for the selected period. Payroll run aborted.");
        }

        batchRepository.saveAll(createdBatches);
        savedPayrollRun.setBatches(createdBatches);
        savedPayrollRun.setStatus(WorkflowStatus.PENDING_APPROVAL);
        
        List<SkippedEmployeeLogResponse> skippedEmployeeInfoList = determineSkippedEmployees(organizationId);

        return new PayrollInitiationResponse(payrollMapper.toDto(savedPayrollRun), skippedEmployeeInfoList);
    }
    
    private List<SalaryDisbursementBatch> createBatchesFromEmployeeList(List<Employee> employees, PayrollRun payrollRun) {
        final int businessBatchSize = payrollProperties.getDisbursement().getBatchSize();
        List<SalaryDisbursementBatch> batches = new ArrayList<>();
        
        for (int start = 0; start < employees.size(); start += businessBatchSize) {
            int end = Math.min(start + businessBatchSize, employees.size());
            List<Employee> sublist = employees.subList(start, end);
            batches.add(createBatchForEmployees(sublist, payrollRun));
        }
        return batches;
    }

    @Transactional(readOnly = true)
    public List<DisbursementBatchResponse> getPendingDisbursementBatches() {
        List<UUID> managedOrgIds = getManagedOrganizationIdsForBankAdmin();
        if (managedOrgIds.isEmpty()) {
            return List.of();
        }
        return batchRepository.findByStatusAndOrganizationIdInWithLineItems(WorkflowStatus.PENDING_APPROVAL, managedOrgIds).stream()
                .map(payrollMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public DisbursementBatchResponse approveDisbursementBatch(UUID batchId) {
        SalaryDisbursementBatch batch = findAndAuthorizeBatch(batchId);
        UUID adminUserId = SecurityUtils.getCurrentUserId();

        if (batch.getStatus() != WorkflowStatus.PENDING_APPROVAL) {
            throw new InvalidStateException("This batch is not in a PENDING_APPROVAL state and cannot be approved.");
        }

        OrganizationBankAccount account = bankAccountRepository.findByOrganizationIdWithPessimisticLock(batch.getOrganizationId())
            .orElseThrow(() -> new EntityNotFoundException("Bank account for organization not found."));

        if (account.getBalance().compareTo(batch.getTotalAmount()) < 0) {
            throw new PayrollProcessException("Insufficient funds in the organization's account. Approval denied.");
        }
        
        account.setBalance(account.getBalance().subtract(batch.getTotalAmount()));
        bankAccountRepository.save(account);
        
        batch.setStatus(WorkflowStatus.APPROVED);
        batch.setApprovedByUserId(adminUserId);
        batch.setProcessedAt(OffsetDateTime.now());
        batch.setRejectionReason(null);
        batch.getLineItems().forEach(item -> item.setStatus(WorkflowStatus.APPROVED));

        SalaryDisbursementBatch savedBatch = batchRepository.save(batch);
        updatePayrollRunStatus(savedBatch.getPayrollRun().getId());
        return payrollMapper.toDto(savedBatch);
    }

    @Transactional
    public DisbursementBatchResponse rejectDisbursementBatch(UUID batchId, String reason) {
        SalaryDisbursementBatch batch = findAndAuthorizeBatch(batchId);
        UUID adminUserId = SecurityUtils.getCurrentUserId();

        if (batch.getStatus() != WorkflowStatus.PENDING_APPROVAL) {
            throw new InvalidStateException("This batch is not in a PENDING_APPROVAL state and cannot be rejected.");
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("A rejection reason must be provided.");
        }
        batch.setStatus(WorkflowStatus.REJECTED);
        batch.setApprovedByUserId(adminUserId);
        batch.setProcessedAt(OffsetDateTime.now());
        batch.setRejectionReason(reason);
        batch.getLineItems().forEach(item -> item.setStatus(WorkflowStatus.REJECTED));

        SalaryDisbursementBatch savedBatch = batchRepository.save(batch);
        updatePayrollRunStatus(savedBatch.getPayrollRun().getId());
        return payrollMapper.toDto(savedBatch);
    }
    
    @Transactional(readOnly = true)
    public List<PayrollRunResponse> getPayrollRunsForMyOrganization() {
        UUID organizationId = getCurrentUsersOrganizationId();
        return payrollRunRepository.findByOrganizationIdOrderByPayrollYearDescPayrollMonthDesc(organizationId)
                .stream()
                .map(payrollMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PayrollRunResponse getPayrollRunDetails(UUID payrollRunId) {
        UUID organizationId = getCurrentUsersOrganizationId();
        PayrollRun run = payrollRunRepository.findByIdAndOrganizationIdWithDetails(payrollRunId, organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Payroll run not found with ID: " + payrollRunId + " for your organization."));
        return payrollMapper.toDto(run);
    }
    
    private List<SkippedEmployeeLogResponse> determineSkippedEmployees(UUID organizationId) {
        List<Employee> allEmployees = employeeRepository.findAllByOrganizationIdWithDetails(organizationId);
        List<Employee> eligibleEmployees = employeeRepository.findAllEligibleForDisbursement(organizationId, WorkflowStatus.ACTIVE, WorkflowStatus.VERIFIED);
        
        Map<UUID, Employee> eligibleEmployeeMap = eligibleEmployees.stream().collect(Collectors.toMap(Employee::getId, Function.identity()));

        return allEmployees.stream()
            .filter(emp -> !eligibleEmployeeMap.containsKey(emp.getId()))
            .map(emp -> {
                String reason = "Unknown issue.";
                if (emp.getAccountStatus() != WorkflowStatus.ACTIVE) {
                    reason = "Employee account is not ACTIVE. Status: " + emp.getAccountStatus();
                } else if (emp.getBankAccountStatus() != WorkflowStatus.VERIFIED) {
                    reason = "Employee bank account is not VERIFIED. Status: " + emp.getBankAccountStatus();
                } else if (emp.getSalaryStructure() == null) {
                    reason = "Salary structure is not defined.";
                }
                return payrollMapper.toDto(new SkippedEmployeeLog(null, null, emp.getId(), emp.getUser().getFullName(), reason, OffsetDateTime.now()));
            })
            .collect(Collectors.toList());
    }

    private SalaryDisbursementBatch createBatchForEmployees(List<Employee> employeesInBatch, PayrollRun payrollRun) {
        BigDecimal batchTotalAmount = BigDecimal.ZERO;
        List<SalaryDisbursementLineItem> lineItems = new ArrayList<>();
        SalaryDisbursementBatch batch = new SalaryDisbursementBatch();
        batch.setPayrollRun(payrollRun);
        batch.setOrganizationId(payrollRun.getOrganizationId());
        batch.setDisbursementMonth(payrollRun.getPayrollMonth());
        batch.setDisbursementYear(payrollRun.getPayrollYear());
        batch.setStatus(WorkflowStatus.PENDING_APPROVAL);
        for (Employee employee : employeesInBatch) {
            BigDecimal netSalary = SalaryUtils.calculateNetSalary(employee.getSalaryStructure());
            batchTotalAmount = batchTotalAmount.add(netSalary);
            SalaryDisbursementLineItem lineItem = new SalaryDisbursementLineItem();
            lineItem.setBatch(batch);
            lineItem.setEmployee(employee);
            lineItem.setNetSalaryCalculated(netSalary);
            lineItem.setStatus(WorkflowStatus.PENDING_APPROVAL);
            lineItems.add(lineItem);
        }
        batch.setTotalAmount(batchTotalAmount);
        batch.setLineItems(lineItems);
        return batch;
    }
    
    private void updatePayrollRunStatus(UUID payrollRunId) {
        PayrollRun payrollRun = payrollRunRepository.findByIdWithBatches(payrollRunId)
                .orElseThrow(() -> new EntityNotFoundException("Payroll Run not found while trying to update status."));
        List<SalaryDisbursementBatch> batches = payrollRun.getBatches();
        if (batches.isEmpty()) {
            payrollRun.setStatus(WorkflowStatus.COMPLETED);
            payrollRunRepository.save(payrollRun);
            return;
        }
        long pendingCount = batches.stream().filter(b -> b.getStatus() == WorkflowStatus.PENDING_APPROVAL).count();
        long approvedCount = batches.stream().filter(b -> b.getStatus() == WorkflowStatus.APPROVED).count();
        long rejectedCount = batches.stream().filter(b -> b.getStatus() == WorkflowStatus.REJECTED).count();
        if (pendingCount > 0) {
            payrollRun.setStatus(WorkflowStatus.PROCESSING);
        } else {
            payrollRun.setProcessedAt(OffsetDateTime.now());
            if (rejectedCount == 0) payrollRun.setStatus(WorkflowStatus.COMPLETED);
            else if (approvedCount == 0) payrollRun.setStatus(WorkflowStatus.REJECTED);
            else payrollRun.setStatus(WorkflowStatus.COMPLETED_WITH_EXCEPTIONS);
        }
        payrollRunRepository.save(payrollRun);
    }

    private SalaryDisbursementBatch findAndAuthorizeBatch(UUID batchId) {
        List<UUID> managedOrgIds = getManagedOrganizationIdsForBankAdmin();
        SalaryDisbursementBatch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new EntityNotFoundException("Disbursement batch not found with ID: " + batchId));
        if (!managedOrgIds.contains(batch.getOrganizationId())) {
            throw new AccessDeniedException("You are not authorized to manage this organization's disbursement batches.");
        }
        return batch;
    }

    private UUID getCurrentUsersOrganizationId() {
        UUID userId = SecurityUtils.getCurrentUserId();
        return employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new AccessDeniedException("Authenticated user is not a registered employee of any organization."))
                .getOrganizationId();
    }

    private List<UUID> getManagedOrganizationIdsForBankAdmin() {
        UUID bankAdminId = SecurityUtils.getCurrentUserId();
        return assignmentRepository.findByUserId(bankAdminId).stream()
                .map(assignment -> assignment.getOrganization().getId())
                .collect(Collectors.toList());
    }
}