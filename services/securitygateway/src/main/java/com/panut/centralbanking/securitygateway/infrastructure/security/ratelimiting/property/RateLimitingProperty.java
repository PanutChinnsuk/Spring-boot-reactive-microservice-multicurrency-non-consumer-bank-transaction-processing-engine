package com.panut.centralbanking.securitygateway.infrastructure.security.ratelimiting.property;

import java.time.Duration;

public interface RateLimitingProperty {
    public Duration apiBandwidthFillGreedyMinutes();
    public int getApiBandwidthMax();
    public int getApiBandwidthFillGreedyMinutes();
    public int getApiBandwidthFillGreedyPerMinutes();
}
