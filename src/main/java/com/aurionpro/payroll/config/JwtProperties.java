package com.aurionpro.payroll.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Component
@ConfigurationProperties(prefix = "jwt")
@Data
public class JwtProperties {

    @NotBlank
    private String secret;

    private AccessToken accessToken;
    private RefreshToken refreshToken;

    @Data
    public static class AccessToken {
        private long expirationMinutes;
    }

    @Data
    public static class RefreshToken {
        private long expirationDays;
    }
}