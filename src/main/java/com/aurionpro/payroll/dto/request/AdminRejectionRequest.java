package com.aurionpro.payroll.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AdminRejectionRequest {
    
    @NotBlank(message = "Rejection reason cannot be blank")
    private String reason;
}