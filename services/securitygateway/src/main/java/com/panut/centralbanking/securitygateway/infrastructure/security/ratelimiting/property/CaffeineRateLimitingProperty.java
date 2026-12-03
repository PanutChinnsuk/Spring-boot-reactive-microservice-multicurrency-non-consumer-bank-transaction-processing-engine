package com.panut.centralbanking.securitygateway.infrastructure.security.ratelimiting.property;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@ConfigurationProperties(prefix = "app.security.rate-limiting.caffeine")
@Data
public class CaffeineRateLimitingProperty implements RateLimitingProperty{
    private int expiresAfterAccessMinutes;
    private int lifeTimeMinutes;
    private int apiBandwidthMax;
    private int apiBandwidthFillGreedyMinutes;
    private int apiBandwidthFillGreedyPerMinutes;
    private int apiMaximumSize;




    public Duration apiBandwidthFillGreedyMinutes() {
        return Duration.ofMinutes(apiBandwidthFillGreedyMinutes);
    }

    public Duration expiresAfterAccessMinutes() {
        return Duration.ofMinutes(expiresAfterAccessMinutes);
    }


}
