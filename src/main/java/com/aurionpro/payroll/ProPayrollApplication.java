package com.aurionpro.payroll;

import com.aurionpro.payroll.config.JwtProperties;
import com.aurionpro.payroll.config.PayrollProperties;
import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableConfigurationProperties({JwtProperties.class, PayrollProperties.class})
@ComponentScan(basePackages = {"com.aurionpro.payroll", "com.aurionpro.payroll.mapper"})
public class ProPayrollApplication {

	public static void main(String[] args) {
		Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
		dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
		SpringApplication.run(ProPayrollApplication.class, args);
	}

}