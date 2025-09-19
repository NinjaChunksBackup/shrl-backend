package com.aurionpro.payroll.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;
import com.aurionpro.payroll.entity.WorkflowStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeResponse {
    private UUID id;
    private String fullName;
    private String email;
    private WorkflowStatus accountStatus;
    private SalaryStructureResponse salaryStructure;
    private OffsetDateTime createdAt;
}