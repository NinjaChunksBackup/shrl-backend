package com.aurionpro.payroll.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;
import com.aurionpro.payroll.entity.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private UUID id;
    private String email;
    private UserRole role;
    private OffsetDateTime createdAt;
}