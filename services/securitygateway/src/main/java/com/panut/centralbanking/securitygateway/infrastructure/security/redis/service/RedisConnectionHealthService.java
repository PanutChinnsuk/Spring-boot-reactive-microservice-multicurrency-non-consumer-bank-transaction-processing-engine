package com.panut.centralbanking.securitygateway.infrastructure.security.redis.service;

import com.panut.centralbanking.securitygateway.infrastructure.security.redis.property.RedisProperty;
import io.lettuce.core.RedisConnectionException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
public class RedisConnectionHealthService {
    private final RedisTemplate<String, String> healthTemplate;
    private final RedisProperty redisProperty;

    public RedisConnectionHealthService(RedisTemplate<String, String> healthTemplate,
                                        RedisProperty redisProperty) {
        this.healthTemplate = healthTemplate;
        this.redisProperty = redisProperty;
    }



    private AtomicReference<LocalDateTime> lastFailedConnection = new AtomicReference<>();
    private AtomicBoolean upStatus = new AtomicBoolean(false);

    private String LOG_NAME = "RedisConnectionHealthService";


    @Scheduled(fixedDelayString = "#{60000 * @redisProperty.getHealthCheckIntervalMinutes}",
    initialDelay = 5000L)
    protected void attemptConnection() {
        try {
            log.info("{} : Attempting redis connection", LOG_NAME);
            healthTemplate.opsForValue()
                    .get("health");
            log.info("{} : Attempted redis connection", LOG_NAME);
            setUp();
        }catch (RedisConnectionFailureException | RedisConnectionException e) {
            setDown();
            log.info("{} : Failed redis connection, error: {}", LOG_NAME,
                    e.getLocalizedMessage());
        }

        log.info("{} : Current upStatus: {}", LOG_NAME, isStatusUp());

    }

    public boolean isStatusUp() {
        return this.upStatus.get();
    }

    public void setDown() {
        this.upStatus.compareAndSet(true, false);
    }

    public void setUp() {
        this.upStatus.compareAndSet(false, true);
    }

    public void justFailedConnection() {
        this.lastFailedConnection.set(LocalDateTime.now());
    }

    public boolean isDuringConnectionFailure() {
        var lastFailedConnection = this.lastFailedConnection
                .get();

        var isDuringFailure = lastFailedConnection != null
                && LocalDateTime.now().minus(Duration.ofMinutes(redisProperty
                .getConnectionAfterFailedBackoffMinutes()))
                .isBefore(lastFailedConnection);
        var isDown = !isStatusUp();

        return isDuringFailure || isDown;
    }


    public Mono<Boolean> isDuringConnectionFailureStartMono() {
        return Mono.defer(() -> {
            return Mono.just(isDuringConnectionFailure());
        });
    }

}
