package com.danghung.ecommerce.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.flyway.FlywayConfigurationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.Map;

@Configuration(proxyBeanMethods = false)
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class ApplicationInitConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    @Bean
    public FlywayConfigurationCustomizer adminSeedPlaceholders(
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.email}") String email,
            @Value("${app.admin.phone-number}") String phoneNumber,
            @Value("${app.admin.full-name}") String fullName,
            @Value("${app.admin.password}") String password) {

        return configuration -> configuration.placeholders(Map.of(
                "seedAdminEmail", email,
                "seedAdminPhone", phoneNumber,
                "seedAdminFullName", fullName,
                "seedAdminPasswordHash", passwordEncoder.encode(password)
        ));
    }
}
