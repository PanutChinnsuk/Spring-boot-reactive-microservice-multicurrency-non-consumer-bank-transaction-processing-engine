package com.panut.centralbanking.securitygateway.infrastructure.security.ratelimiting.config;

import com.panut.centralbanking.securitygateway.infrastructure.security.ratelimiting.property.CaffeineRateLimitingProperty;
import com.panut.centralbanking.securitygateway.infrastructure.security.ratelimiting.property.RateLimitingProperty;
import com.panut.centralbanking.securitygateway.infrastructure.security.ratelimiting.property.RedisRateLimitingProperty;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.BandwidthBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BandwidthConfig {
    private final RedisRateLimitingProperty redis;
    private final CaffeineRateLimitingProperty caffeine;

    public BandwidthConfig(RedisRateLimitingProperty redis,
                           CaffeineRateLimitingProperty caffeine) {
        this.redis = redis;
        this.caffeine = caffeine;
    }



    private Bandwidth defaultApi(RateLimitingProperty property) {
        return BandwidthBuilder
                .builder()
                .capacity(property.getApiBandwidthMax())
                .refillGreedy(property.getApiBandwidthFillGreedyPerMinutes(), property
                        .apiBandwidthFillGreedyMinutes())
                .build();
    }


    @Bean
    public Bandwidth redisApiBandwidth() {
        return defaultApi(redis);
    }



    @Bean
    public Bandwidth caffeineApiBandwidth() {
        return defaultApi(caffeine);
    }


}
