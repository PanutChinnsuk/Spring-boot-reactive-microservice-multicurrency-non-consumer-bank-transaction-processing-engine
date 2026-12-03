package com.panut.centralbanking.securitygateway.property;


import com.panut.centralbanking.securitygateway.IntegrationDevTest;
import com.panut.centralbanking.securitygateway.infrastructure.security.ratelimiting.property.CaffeineRateLimitingProperty;
import com.panut.centralbanking.securitygateway.infrastructure.security.ratelimiting.property.RedisRateLimitingProperty;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class CaffeineRateLimitingPropertyTest implements IntegrationDevTest {
    @Autowired
    private CaffeineRateLimitingProperty property;


    @Test
    public void shouldApplied() {
        Assertions.assertTrue(property.getApiBandwidthMax() > 0);
        Assertions.assertTrue(property.getApiBandwidthFillGreedyMinutes() > 0);
        Assertions.assertTrue(property.getApiBandwidthFillGreedyPerMinutes() > 0);
        Assertions.assertTrue(property.getLifeTimeMinutes() > 0);
        Assertions.assertTrue(property.getExpiresAfterAccessMinutes() > 0);
        Assertions.assertTrue(property.getApiMaximumSize() > 0);

    }
}
