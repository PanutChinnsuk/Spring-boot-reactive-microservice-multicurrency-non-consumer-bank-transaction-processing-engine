package com.panut.centralbanking.securitygateway.infrastructure.security.redis.template;

import com.panut.centralbanking.securitygateway.infrastructure.modelread.AccessSession;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class AccessStoreTemplate {



    @Bean
    public ReactiveRedisTemplate<String, AccessSession> accessSessionTemplate(
            ReactiveRedisConnectionFactory factory
    ) {
        JacksonJsonRedisSerializer valueSerializer
                = new JacksonJsonRedisSerializer<>(AccessSession.class);
        RedisSerializer keySerializer = new StringRedisSerializer();

        RedisSerializationContext<String, AccessSession>
                context = RedisSerializationContext
                .newSerializationContext(keySerializer)
                .value(valueSerializer)
                .build();


        ReactiveRedisTemplate<String, AccessSession> template =
                new ReactiveRedisTemplate<>(factory, context);



        return template;
    }

}
