package com.aurionpro.payroll.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ConcernResolveRequest {
    
    @NotBlank(message = "Resolution notes cannot be blank")
    private String resolutionNotes;
}