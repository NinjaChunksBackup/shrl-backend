package com.aurionpro.payroll.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class OrganizationCreateAndProvisionRequest {

    @NotBlank(message = "Organization name is required")
    @Size(min = 2, max = 255)
    private String organizationName;

    @NotNull(message = "Admin details are required")
    @Valid
    private AdminDetails admin;

    @Data
    public static class AdminDetails {
        
        @NotBlank(message = "Admin full name is required")
        @Size(max = 255)
        private String fullName;

        @NotBlank(message = "Admin email is required")
        @Email(message = "Admin email must be a valid format")
        private String email;

        @NotBlank(message = "Admin password is required")
        @Size(min = 8)
        private String password;
    }
}