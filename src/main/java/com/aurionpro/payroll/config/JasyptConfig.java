package com.aurionpro.payroll.config;

import org.jasypt.encryption.pbe.PooledPBEStringEncryptor;
import org.jasypt.encryption.pbe.PBEStringEncryptor;
import org.jasypt.iv.RandomIvGenerator;
import org.jasypt.salt.RandomSaltGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JasyptConfig {

    private static final String JASYPT_ALGORITHM = "PBEWithHMACSHA512AndAES_256";

    @Value("${jasypt.encryptor.password}")
    private String encryptionPassword;

    @Bean("jasyptStringEncryptor")
    public PBEStringEncryptor stringEncryptor() {
        PooledPBEStringEncryptor encryptor = new PooledPBEStringEncryptor();
        
        encryptor.setAlgorithm(JASYPT_ALGORITHM); 
        encryptor.setIvGenerator(new RandomIvGenerator());
        encryptor.setSaltGenerator(new RandomSaltGenerator());
        encryptor.setPoolSize(4);
        encryptor.setPassword(encryptionPassword);
        
        return encryptor;
    }
}