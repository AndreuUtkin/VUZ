package com.vuz.demo.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    private String secret = "your-secret-key-change-in-production-minimum-256-bits";
    private long expiration = 86400000; // 24 часа в миллисекундах
    private String issuer = "department-service";
}