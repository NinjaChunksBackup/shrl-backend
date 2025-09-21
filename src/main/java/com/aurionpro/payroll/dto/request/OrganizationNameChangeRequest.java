package com.aurionpro.payroll.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class OrganizationNameChangeRequest {

    @NotBlank(message = "New organization name is required")
    @Size(min = 2, max = 255)
    private String newName;
}