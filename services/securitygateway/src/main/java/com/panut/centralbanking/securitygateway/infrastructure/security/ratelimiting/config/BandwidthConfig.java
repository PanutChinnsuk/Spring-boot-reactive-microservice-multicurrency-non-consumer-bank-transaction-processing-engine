package com.panut.centralbanking.securitygateway.infrastructure.security.ratelimiting.config;

import com.panut.centralbanking.securitygateway.infrastructure.security.ratelimiting.property.RedisRateLimitingProperty;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.BandwidthBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BandwidthConfig {
    private final RedisRateLimitingProperty property;

    public BandwidthConfig(RedisRateLimitingProperty property) {
        this.property = property;
    }

    @Bean
    public Bandwidth apiBandwidth() {
        return BandwidthBuilder
                .builder()
                .capacity(property.getApiBandwidthMax())
                .refillGreedy(property.getApiBandwidthFillGreedyPerMinutes(), property
                        .apiBandwidthFillGreedyMinutes())
                .build();
    }



}
