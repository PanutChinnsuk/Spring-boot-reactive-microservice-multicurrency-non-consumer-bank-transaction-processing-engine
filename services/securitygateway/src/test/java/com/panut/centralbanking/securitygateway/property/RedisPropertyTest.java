package com.panut.centralbanking.securitygateway.property;


import com.panut.centralbanking.securitygateway.IntegrationDevTest;
import com.panut.centralbanking.securitygateway.infrastructure.security.redis.property.RedisProperty;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class RedisPropertyTest implements IntegrationDevTest {
    @Autowired
    private RedisProperty redisProperty;


    @Test
    public void shouldApplied() {
        Assertions.assertTrue(redisProperty.getHealthCheckIntervalMinutes() > 0);
        Assertions.assertTrue(redisProperty.getConnectionAfterFailedBackoffMinutes() > 0);
        Assertions.assertTrue(redisProperty.getCommandTimeoutSeconds() > 0);
        Assertions.assertTrue(redisProperty.getShutdownTimeoutSeconds() > 0);
        Assertions.assertTrue(redisProperty.getSocketTimeoutSeconds() > 0);
        Assertions.assertTrue(redisProperty.getAccessExpiresMinutes() > 0);
        Assertions.assertNotNull(redisProperty.getHost());
        Assertions.assertTrue(redisProperty.getPort() > 0);
    }
}
