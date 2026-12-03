package com.panut.centralbanking.securitygateway.infrastructure.security.ratelimiting.caffeine;

import com.github.benmanes.caffeine.cache.AsyncCache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import com.panut.centralbanking.securitygateway.infrastructure.security.ratelimiting.property.CaffeineRateLimitingProperty;
import io.github.bucket4j.Bucket;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class CaffeineBucketCache {
    private final CaffeineRateLimitingProperty property;

    public CaffeineBucketCache(CaffeineRateLimitingProperty property) {
        this.property = property;
    }


    @Bean
    public AsyncCache<String, Bucket> asyncApiCache() {
        return Caffeine.newBuilder()
                .maximumSize(property.getApiMaximumSize())
                .expireAfterAccess(property.expiresAfterAccessMinutes())
                .buildAsync();
    }

}
