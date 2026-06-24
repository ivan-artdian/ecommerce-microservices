package com.ecommerce.auth.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "jwt")
@Data
public class JwtProperties {

    private String secret;
    private long expirationMs = 900_000L;       // 15 min
    private long refreshExpirationMs = 604_800_000L; // 7 days
}
