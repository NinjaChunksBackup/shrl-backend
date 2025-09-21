package com.aurionpro.payroll.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ConcernCreateRequest {
    @NotBlank
    @Size(max = 255)
    private String subject;

    @NotBlank
    private String description;
}