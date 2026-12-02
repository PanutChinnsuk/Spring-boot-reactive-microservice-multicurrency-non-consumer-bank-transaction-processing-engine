package com.panut.centralbanking.securitygateway.infrastructure.security.ratelimiting.redis.config;

import com.panut.centralbanking.securitygateway.infrastructure.security.ratelimiting.property.RedisRateLimitingProperty;
import com.panut.centralbanking.securitygateway.infrastructure.security.redis.property.RedisProperty;
import io.github.bucket4j.distributed.ExpirationAfterWriteStrategy;
import io.github.bucket4j.distributed.proxy.AsyncProxyManager;
import io.github.bucket4j.redis.lettuce.Bucket4jLettuce;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.codec.ByteArrayCodec;
import io.lettuce.core.codec.RedisCodec;
import io.lettuce.core.codec.StringCodec;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class RedisProxyManagerConfig {
    private final RedisProperty redisProperty;
    private final RedisRateLimitingProperty rateLimitingProperty;

    public RedisProxyManagerConfig(RedisProperty redisProperty,
                                   RedisRateLimitingProperty rateLimitingProperty) {
        this.redisProperty = redisProperty;
        this.rateLimitingProperty = rateLimitingProperty;
    }

    private StatefulRedisConnection<String, byte[]> statefulRedisConnection() {
        var redisClient = redisProperty.getConnectionClient();
        redisClient.setOptions(redisProperty.defaultClientOption());

        return redisClient.connect(
                RedisCodec.of(
                        StringCodec.UTF8,
                        ByteArrayCodec.INSTANCE
                )
        );
    }

    @Bean
    public AsyncProxyManager<String> lettuceBasedProxyManager() {
        return Bucket4jLettuce
                .casBasedBuilder(statefulRedisConnection())
                .expirationAfterWrite(
                        ExpirationAfterWriteStrategy
                                .basedOnTimeForRefillingBucketUpToMax(
                                        rateLimitingProperty
                                                .evictionJitterSeconds()))
                .build()
                .asAsync();
    }
}
