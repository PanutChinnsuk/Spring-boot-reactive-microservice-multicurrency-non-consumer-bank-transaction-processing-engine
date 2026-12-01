package com.panut.centralbanking.securitygateway.infrastructure.security.redis.property;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component("redisProperty")
@ConfigurationProperties("spring.data.redis")
@Data
public class RedisProperty {
    private int healthCheckIntervalMinutes;
    private int connectionAfterFailedBackoffMinutes;
    private int commandTimeoutSeconds;
    private int socketTimeoutSeconds;
    private int shutdownTimeoutSeconds;
    private int accessExpiresMinutes;



    public Duration getAccessExpiresMinutesDuration() {
        return Duration.ofMinutes(accessExpiresMinutes);
    }

}
