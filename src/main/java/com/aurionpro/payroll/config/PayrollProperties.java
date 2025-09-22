package com.aurionpro.payroll.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;

@Component
@ConfigurationProperties(prefix = "payroll")
@Data
public class PayrollProperties {

    private Disbursement disbursement = new Disbursement();
    private Organization organization = new Organization();

    @Data
    public static class Disbursement {
        @Min(value = 1, message = "Batch size must be at least 1")
        private int batchSize;
    }

    @Data
    public static class Organization {
        @DecimalMin(value = "0.0", message = "Default balance must be a positive value")
        private BigDecimal defaultAccountBalance;
    }
}