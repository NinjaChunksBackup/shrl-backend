package com.aurionpro.payroll.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayrollInitiationResponse {

    private PayrollRunResponse payrollRun;
    private List<SkippedEmployeeLogResponse> skippedEmployees;

}