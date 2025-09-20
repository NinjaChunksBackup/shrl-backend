package com.aurionpro.payroll.dto.response;

import lombok.Data;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class SkippedEmployeeLogResponse {
    private UUID employeeId;
    private String employeeFullName;
    private String reason;
    private OffsetDateTime loggedAt;
}