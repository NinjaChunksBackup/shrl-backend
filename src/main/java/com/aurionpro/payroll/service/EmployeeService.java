package com.aurionpro.payroll.service;

import com.aurionpro.payroll.dto.request.BankAccountUpdateRequest;
import com.aurionpro.payroll.dto.request.EmployeeCreateRequest;
import com.aurionpro.payroll.dto.request.EmployeeUpdateRequest;
import com.aurionpro.payroll.dto.request.SalaryStructureRequest;
import com.aurionpro.payroll.dto.response.BankAccountUpdateResponse;
import com.aurionpro.payroll.dto.response.EmployeeResponse;
import com.aurionpro.payroll.dto.response.SalaryHistoryDetailResponse;
import com.aurionpro.payroll.dto.response.SalaryStructureResponse;
import com.aurionpro.payroll.entity.*;
import com.aurionpro.payroll.mapper.ApplicationMapper;
import com.aurionpro.payroll.mapper.EmployeeMapper;
import com.aurionpro.payroll.mapper.PayrollMapper;
import com.aurionpro.payroll.repository.BankAccountUpdateRequestRepository;
import com.aurionpro.payroll.repository.EmployeeRepository;
import com.aurionpro.payroll.repository.SalaryDisbursementLineItemRepository;
import com.aurionpro.payroll.repository.UserRepository;
import com.aurionpro.payroll.security.SecurityUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.jasypt.encryption.pbe.PBEStringEncryptor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SalaryDisbursementLineItemRepository lineItemRepository;
    private final FileUploadService fileUploadService;
    private final BankAccountUpdateRequestRepository bankRequestRepository;
    private final EmployeeMapper employeeMapper;
    private final PayrollMapper payrollMapper;
    private final ApplicationMapper applicationMapper;
    
    @Qualifier("jasyptStringEncryptor")
    private final PBEStringEncryptor stringEncryptor;
    
    @Transactional
    public EmployeeResponse createEmployee(EmployeeCreateRequest request) {
        UUID organizationId = getCurrentUsersOrganizationId();
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.EMPLOYEE);
        User savedUser = userRepository.save(user);
        Employee employee = new Employee();
        employee.setOrganizationId(organizationId);
        employee.setUser(savedUser);
        employee.setAccountStatus(WorkflowStatus.INACTIVE);
        employee.setBankAccountStatus(WorkflowStatus.PENDING_DOCUMENT_UPLOAD);
        return employeeMapper.toDto(employeeRepository.save(employee));
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> getEmployeesForCurrentOrganization() {
        UUID organizationId = getCurrentUsersOrganizationId();
        return employeeRepository.findAllByOrganizationIdWithDetails(organizationId)
            .stream().map(employeeMapper::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeByIdForCurrentOrganization(UUID employeeId) {
        UUID organizationId = getCurrentUsersOrganizationId();
        Employee employee = employeeRepository.findByIdAndOrganizationIdWithDetails(employeeId, organizationId)
            .orElseThrow(() -> new EntityNotFoundException("Employee not found with ID: " + employeeId + " in your organization."));
        return employeeMapper.toDto(employee);
    }

    @Transactional
    public EmployeeResponse updateEmployeeDetails(UUID employeeId, com.aurionpro.payroll.dto.request.EmployeeUpdateRequest request) {
        UUID organizationId = getCurrentUsersOrganizationId();
        Employee employee = employeeRepository.findByIdAndOrganizationIdWithDetails(employeeId, organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found with ID: " + employeeId));
        User user = employee.getUser();
        user.setFullName(request.getFullName());
        userRepository.save(user);
        return employeeMapper.toDto(employee);
    }

    @Transactional
    public SalaryStructureResponse updateEmployeeSalaryStructure(UUID employeeId, SalaryStructureRequest request) {
        UUID organizationId = getCurrentUsersOrganizationId();
        Employee employee = employeeRepository.findByIdAndOrganizationIdWithDetails(employeeId, organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found with ID: " + employeeId));
        SalaryStructure salary = employee.getSalaryStructure();
        if (salary == null) {
            salary = new SalaryStructure();
            salary.setEmployee(employee);
            salary.setCreatedAt(OffsetDateTime.now());
        }
        salary.setBasicSalary(request.getBasicSalary());
        salary.setHra(request.getHra());
        salary.setDa(request.getDa());
        salary.setPfContributionEmployee(request.getPfContributionEmployee());
        salary.setPfContributionEmployer(request.getPfContributionEmployer());
        salary.setOtherAllowances(request.getOtherAllowances());
        salary.setUpdatedAt(OffsetDateTime.now());
        employee.setSalaryStructure(salary);
        employeeRepository.save(employee); 
        return employeeMapper.toDto(salary);
    }

    @Transactional
    public void disableEmployee(UUID employeeId) {
        UUID organizationId = getCurrentUsersOrganizationId();
        Employee employee = employeeRepository.findByIdAndOrganizationIdWithDetails(employeeId, organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found with ID: " + employeeId));
        employee.setAccountStatus(WorkflowStatus.DISABLED);
        employeeRepository.save(employee);
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getMyProfile() {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        Employee employee = employeeRepository.findByUserIdWithUser(currentUserId)
            .orElseThrow(() -> new EntityNotFoundException("Employee profile not found for current user."));
        return employeeMapper.toDto(employee);
    }
    
    @Transactional(readOnly = true)
    public List<SalaryHistoryDetailResponse> getMySalaryHistory() {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        Employee employee = employeeRepository.findByUserId(currentUserId)
                .orElseThrow(() -> new EntityNotFoundException("Employee profile not found for current user."));
        
        return lineItemRepository.findByEmployeeIdWithDetailsOrderByDateDesc(employee.getId())
                .stream()
                .map(payrollMapper::toDto)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public BankAccountUpdateResponse requestBankAccountUpdate(BankAccountUpdateRequest updateRequest, MultipartFile proofDocument) throws IOException {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        Employee employee = employeeRepository.findByUserId(currentUserId)
             .orElseThrow(() -> new EntityNotFoundException("Employee profile not found for current user."));
        
        String documentUrl = fileUploadService.uploadFile(proofDocument);
        String encryptedNewDetails = stringEncryptor.encrypt(updateRequest.getNewAccountDetails());

        com.aurionpro.payroll.entity.BankAccountUpdateRequest request = new com.aurionpro.payroll.entity.BankAccountUpdateRequest();
        request.setEmployee(employee);
        request.setNewBankDetailsEncrypted(encryptedNewDetails);
        request.setProofDocumentUrl(documentUrl);
        request.setStatus(WorkflowStatus.PENDING_APPROVAL);
        request.setRequestedAt(OffsetDateTime.now());

        return applicationMapper.toDto(bankRequestRepository.save(request));
    }

    private UUID getCurrentUsersOrganizationId() {
        UUID userId = SecurityUtils.getCurrentUserId();
        return employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new AccessDeniedException("Authenticated user is not a registered employee of any organization."))
                .getOrganizationId();
    }
}