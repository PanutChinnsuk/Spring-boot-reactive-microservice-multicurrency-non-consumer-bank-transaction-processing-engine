package com.panut.centralbanking.transactionservice.application.property;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@ConfigurationProperties(prefix = "service-caching")
@Data
public class ServiceCachingProperty {
    private boolean enabled;
    private int expiryHours;
    private long version;


    public LocalDateTime getExpiry() {
        return LocalDateTime.now()
                .plusHours(expiryHours);
    }
}
