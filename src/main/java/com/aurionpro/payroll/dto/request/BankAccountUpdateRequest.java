package com.aurionpro.payroll.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BankAccountUpdateRequest {

    @NotBlank(message = "New account details cannot be blank.")
    private String newAccountDetails;
}