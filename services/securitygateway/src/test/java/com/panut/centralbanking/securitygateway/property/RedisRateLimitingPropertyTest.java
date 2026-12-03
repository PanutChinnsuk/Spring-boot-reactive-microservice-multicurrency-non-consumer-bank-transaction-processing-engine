package com.panut.centralbanking.securitygateway.property;


import com.panut.centralbanking.securitygateway.IntegrationDevTest;
import com.panut.centralbanking.securitygateway.infrastructure.security.ratelimiting.property.RedisRateLimitingProperty;
import com.panut.centralbanking.securitygateway.infrastructure.security.redis.property.RedisProperty;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class RedisRateLimitingPropertyTest implements IntegrationDevTest {
    @Autowired
    private RedisRateLimitingProperty property;


    @Test
    public void shouldApplied() {
        Assertions.assertTrue(property.getApiBandwidthMax() > 0);
        Assertions.assertTrue(property.getApiBandwidthFillGreedyMinutes() > 0);
        Assertions.assertTrue(property.getApiBandwidthFillGreedyPerMinutes() > 0);
        Assertions.assertTrue(property.getLifeTimeMinutes() > 0);
        Assertions.assertTrue(property.getEvictionJitterSeconds() > 0);



    }
}
