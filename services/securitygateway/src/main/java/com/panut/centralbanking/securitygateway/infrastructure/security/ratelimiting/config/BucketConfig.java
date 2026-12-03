package com.panut.centralbanking.securitygateway.infrastructure.security.ratelimiting.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

@Configuration
public class BucketConfig {
    private final Bandwidth redisApiBandwidth;
    private final Bandwidth caffeineApiBandwidth;

    public BucketConfig(Bandwidth redisApiBandwidth,
                        Bandwidth caffeineApiBandwidth) {
        this.redisApiBandwidth = redisApiBandwidth;
        this.caffeineApiBandwidth = caffeineApiBandwidth;
    }

    private Bucket defaultBucket(Bandwidth bandwidth) {
        return Bucket.builder()
                .addLimit(bandwidth)
                .build();
    }

    public Bucket caffeineApiBucket() {
        return defaultBucket(caffeineApiBandwidth);
    }

    public Supplier<CompletableFuture<BucketConfiguration>> redisApiBucket() {
        return () -> CompletableFuture
                .completedFuture(BucketConfiguration.builder()
                        .addLimit(redisApiBandwidth)
                        .build());
    }
}
