package com.panut.centralbanking.securitygateway.infrastructure.security.redis.config;

import com.panut.centralbanking.securitygateway.infrastructure.security.redis.property.RedisProperty;
import io.lettuce.core.ClientOptions;
import io.lettuce.core.SocketOptions;
import org.springframework.boot.data.redis.autoconfigure.LettuceClientConfigurationBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class LettuceConnectionConfig {
    private final RedisProperty redisProperty;

    public LettuceConnectionConfig(RedisProperty redisProperty) {
        this.redisProperty = redisProperty;
    }

    @Bean
    public LettuceClientConfigurationBuilderCustomizer
    lettuceClientConfigurationBuilderCustomizer() {
        return customizer -> {
            customizer.commandTimeout(
                    Duration.ofSeconds(redisProperty.getCommandTimeoutSeconds())
            );
        };
    }
}
