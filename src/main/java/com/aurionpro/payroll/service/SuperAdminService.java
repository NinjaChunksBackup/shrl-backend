package com.aurionpro.payroll.service;

import com.aurionpro.payroll.dto.request.BankAdminCreateRequest;
import com.aurionpro.payroll.dto.request.OrganizationCreateAndProvisionRequest;
import com.aurionpro.payroll.dto.response.OrganizationResponse;
import com.aurionpro.payroll.dto.response.UserResponse;
import com.aurionpro.payroll.entity.*;
import com.aurionpro.payroll.mapper.OrganizationMapper;
import com.aurionpro.payroll.mapper.UserMapper;
import com.aurionpro.payroll.repository.EmployeeRepository;
import com.aurionpro.payroll.repository.OrganizationOnboardingApplicationRepository;
import com.aurionpro.payroll.repository.OrganizationRepository;
import com.aurionpro.payroll.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SuperAdminService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationOnboardingApplicationRepository onboardingApplicationRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final OrganizationMapper organizationMapper;

    @Transactional
    public UserResponse createBankAdmin(BankAdminCreateRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }

        User bankAdmin = new User();
        bankAdmin.setId(UUID.randomUUID());
        bankAdmin.setFullName(request.getFullName());
        bankAdmin.setEmail(request.getEmail());
        bankAdmin.setPassword(passwordEncoder.encode(request.getPassword()));
        bankAdmin.setRole(UserRole.BANK_ADMIN);
        bankAdmin.setAccountStatus(WorkflowStatus.ACTIVE);
        
        return userMapper.toDto(userRepository.save(bankAdmin));
    }

    @Transactional
    public OrganizationResponse createAndProvisionOrganization(OrganizationCreateAndProvisionRequest request) {
        if (organizationRepository.findByName(request.getOrganizationName()).isPresent()) {
            throw new IllegalArgumentException("An organization with this name already exists.");
        }
        if (userRepository.findByEmail(request.getAdmin().getEmail()).isPresent()) {
            throw new IllegalArgumentException("An account with this admin email already exists.");
        }

        Organization org = new Organization();
        org.setName(request.getOrganizationName());
        org.setVerificationStatus(WorkflowStatus.PENDING_DOCUMENT_UPLOAD);
        org.setAccountStatus(WorkflowStatus.INACTIVE);
        Organization savedOrg = organizationRepository.save(org);

        User orgAdminUser = new User();
        orgAdminUser.setId(UUID.randomUUID());
        orgAdminUser.setFullName(request.getAdmin().getFullName());
        orgAdminUser.setEmail(request.getAdmin().getEmail());
        orgAdminUser.setPassword(passwordEncoder.encode(request.getAdmin().getPassword()));
        orgAdminUser.setRole(UserRole.ORGANIZATION_ADMIN);
        orgAdminUser.setAccountStatus(WorkflowStatus.ACTIVE);
        User savedAdminUser = userRepository.save(orgAdminUser);

        Employee adminAsEmployee = new Employee();
        adminAsEmployee.setOrganizationId(savedOrg.getId());
        adminAsEmployee.setUser(savedAdminUser);
        adminAsEmployee.setAccountStatus(WorkflowStatus.INACTIVE);
        adminAsEmployee.setBankAccountStatus(WorkflowStatus.PENDING_DOCUMENT_UPLOAD);
        employeeRepository.save(adminAsEmployee);

        OrganizationOnboardingApplication application = new OrganizationOnboardingApplication();
        application.setOrganization(savedOrg);
        application.setStatus(WorkflowStatus.PENDING_DOCUMENT_UPLOAD);
        application.setSubmittedByUserId(savedAdminUser.getId());
        onboardingApplicationRepository.save(application);

        return organizationMapper.toDto(savedOrg);
    }

    @Transactional
    public void disableBankAdmin(UUID bankAdminUserId) {
        User user = userRepository.findById(bankAdminUserId)
            .orElseThrow(() -> new EntityNotFoundException("User not found with ID: " + bankAdminUserId));

        if (user.getRole() != UserRole.BANK_ADMIN) {
            throw new IllegalArgumentException("This user is not a Bank Admin.");
        }

        user.setAccountStatus(WorkflowStatus.DISABLED);
        userRepository.save(user);
    }

    @Transactional
    public void disableOrganizationAdmin(UUID orgAdminUserId) {
        User user = userRepository.findById(orgAdminUserId)
            .orElseThrow(() -> new EntityNotFoundException("User not found with ID: " + orgAdminUserId));

        if (user.getRole() != UserRole.ORGANIZATION_ADMIN) {
            throw new IllegalArgumentException("This user is not an Organization Admin.");
        }

        user.setAccountStatus(WorkflowStatus.DISABLED);
        userRepository.save(user);
    }
}