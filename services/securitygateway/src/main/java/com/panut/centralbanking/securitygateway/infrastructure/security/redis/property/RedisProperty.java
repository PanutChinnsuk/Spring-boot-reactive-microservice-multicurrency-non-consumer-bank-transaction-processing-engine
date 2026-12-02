package com.panut.centralbanking.securitygateway.infrastructure.security.redis.property;


import io.lettuce.core.*;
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
    private String host;
    private int port;



    public Duration getAccessExpiresMinutesDuration() {
        return Duration.ofMinutes(accessExpiresMinutes);
    }


    public RedisClient getConnectionClient() {
        return RedisClient
                .create(RedisURI.builder()
                                .withHost(host)
                                .withPort(port)
                                .build()
                );
    }

    public ClientOptions defaultClientOption() {
        var timeOut = TimeoutOptions
                .builder()
                .fixedTimeout(Duration.ofSeconds(commandTimeoutSeconds))
                .build();
        var socket = SocketOptions
                .builder()
                .connectTimeout(Duration.ofSeconds(socketTimeoutSeconds))
                .build();


        return ClientOptions
                .builder()
                .timeoutOptions(timeOut)
                .socketOptions(socket)
                .build();
    }
}
