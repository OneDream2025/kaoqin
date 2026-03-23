package com.attendance.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {

    private String secret = "attendance-system-secret-key-2024";
    private long expiration = 86400000;
    private String header = "Authorization";
    private String prefix = "Bearer ";
}
