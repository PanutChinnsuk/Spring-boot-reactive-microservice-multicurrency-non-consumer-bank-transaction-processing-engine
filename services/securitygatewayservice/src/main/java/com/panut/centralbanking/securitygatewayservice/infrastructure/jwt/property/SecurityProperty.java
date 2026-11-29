package com.panut.centralbanking.securitygatewayservice.infrastructure.jwt.property;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.security.core")
@Data
public class SecurityProperty {
    private String apiKey;
    private int hourOffset;
}
