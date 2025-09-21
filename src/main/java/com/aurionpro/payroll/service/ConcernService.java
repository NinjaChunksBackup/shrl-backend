package com.aurionpro.payroll.service;

import com.aurionpro.payroll.dto.request.ConcernCreateRequest;
import com.aurionpro.payroll.dto.response.ConcernResponse;
import com.aurionpro.payroll.entity.Concern;
import com.aurionpro.payroll.entity.Employee;
import com.aurionpro.payroll.entity.WorkflowStatus;
import com.aurionpro.payroll.mapper.ConcernMapper;
import com.aurionpro.payroll.repository.ConcernRepository;
import com.aurionpro.payroll.repository.EmployeeRepository;
import com.aurionpro.payroll.security.SecurityUtils;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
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
public class ConcernService {

    private final ConcernRepository concernRepository;
    private final EmployeeRepository employeeRepository;
    private final FileUploadService fileUploadService;
    private final ConcernMapper concernMapper;

    @Transactional
    public ConcernResponse createConcern(ConcernCreateRequest request, MultipartFile attachment) throws IOException {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        Employee employee = employeeRepository.findByUserId(currentUserId)
            .orElseThrow(() -> new EntityNotFoundException("Employee profile not found for current user."));

        Concern concern = new Concern();
        concern.setEmployee(employee);
        concern.setSubject(request.getSubject());
        concern.setDescription(request.getDescription());
        concern.setCreatedAt(OffsetDateTime.now());
        concern.setStatus(WorkflowStatus.PENDING);

        if (attachment != null && !attachment.isEmpty()) {
            String attachmentUrl = fileUploadService.uploadFile(attachment);
            concern.setAttachmentUrl(attachmentUrl);
        }

        return concernMapper.toDto(concernRepository.save(concern));
    }

    @Transactional(readOnly = true)
    public List<ConcernResponse> getMyConcerns() {
        UUID currentUserId = SecurityUtils.getCurrentUserId();
        Employee employee = employeeRepository.findByUserId(currentUserId)
            .orElseThrow(() -> new EntityNotFoundException("Employee profile not found for current user."));
        
        return concernRepository.findByEmployeeIdOrderByCreatedAtDesc(employee.getId())
                .stream()
                .map(concernMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ConcernResponse> getConcernsForMyOrganization() {
        UUID organizationId = getCurrentUsersOrganizationId();
        return concernRepository.findByOrganizationIdOrderByCreatedAtDesc(organizationId)
                .stream()
                .map(concernMapper::toDto)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public ConcernResponse resolveConcern(UUID concernId, String resolutionNotes) {
        UUID organizationId = getCurrentUsersOrganizationId();
        UUID adminUserId = SecurityUtils.getCurrentUserId();

        Concern concern = concernRepository.findById(concernId)
            .orElseThrow(() -> new EntityNotFoundException("Concern not found with ID: " + concernId));

        if (!concern.getEmployee().getOrganizationId().equals(organizationId)) {
            throw new AccessDeniedException("You do not have permission to resolve this concern.");
        }

        concern.setStatus(WorkflowStatus.COMPLETED);
        concern.setResolutionNotes(resolutionNotes);
        concern.setResolvedByUserId(adminUserId);
        concern.setResolvedAt(OffsetDateTime.now());

        return concernMapper.toDto(concernRepository.save(concern));
    }

    private UUID getCurrentUsersOrganizationId() {
        UUID userId = SecurityUtils.getCurrentUserId();
        return employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new AccessDeniedException("Authenticated user is not a registered employee of any organization."))
                .getOrganizationId();
    }
}