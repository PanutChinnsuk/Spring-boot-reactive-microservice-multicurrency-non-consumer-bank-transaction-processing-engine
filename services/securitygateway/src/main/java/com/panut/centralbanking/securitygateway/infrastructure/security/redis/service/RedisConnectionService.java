package com.panut.centralbanking.securitygateway.infrastructure.security.redis.service;

import com.panut.centralbanking.securitygateway.infrastructure.security.redis.property.RedisProperty;
import io.lettuce.core.RedisException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@Slf4j
public class RedisConnectionService {
    private final RedisConnectionHealthService connectionHealthService;
    private final RedisProperty redisProperty;

    public RedisConnectionService(RedisConnectionHealthService connectionHealthService,
                                  RedisProperty redisProperty) {
        this.connectionHealthService = connectionHealthService;
        this.redisProperty = redisProperty;
    }


    private String LOG_NAME = "RedisConnectionService";

    public <K,V> Mono<V> get(final K key,
                          final ReactiveRedisTemplate<K,V> anyReactiveTemplate) {
        if (connectionHealthService.isDuringConnectionFailure())
            return Mono.empty();

        return anyReactiveTemplate.opsForValue().get(key)
                .onErrorResume(error -> {
                    log.error("{} : Failed to data access, error: {}", LOG_NAME,
                            error.getLocalizedMessage());

                    return Mono.empty();
                });

    }

    public <K,V> Mono<Void> put(final K key,
                                final V value,
                                final ReactiveRedisTemplate<K,V> anyReactiveTemplate) {
        if (connectionHealthService.isDuringConnectionFailure())
            return Mono.empty();


        return anyReactiveTemplate.opsForValue()
                .set(key, value, redisProperty.getAccessExpiresMinutesDuration())
                .then()
                .onErrorResume(error -> {
                    log.error("{} : Failed to set data for access, error: {}", LOG_NAME,
                            error.getLocalizedMessage());

                    return Mono.empty();
                });



    }
}
