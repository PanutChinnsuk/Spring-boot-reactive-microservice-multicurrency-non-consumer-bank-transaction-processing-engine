package com.panut.centralbanking.securitygateway.infrastructure.security.access;

import com.panut.centralbanking.securitygateway.infrastructure.mapmodel.AccessSession;
import com.panut.centralbanking.securitygateway.infrastructure.security.redis.service.RedisConnectionHealthService;
import com.panut.centralbanking.securitygateway.infrastructure.security.redis.service.RedisConnectionService;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class AccessService {
    private final ReactiveRedisTemplate<String, AccessSession> accessSessionTemplate;
    private final RedisConnectionHealthService connectionHealthService;
    private final RedisConnectionService redisConnectionService;

    public AccessService(ReactiveRedisTemplate<String, AccessSession> accessSessionTemplate,
                         RedisConnectionHealthService connectionHealthService,
                         RedisConnectionService redisConnectionService) {
        this.accessSessionTemplate = accessSessionTemplate;
        this.connectionHealthService = connectionHealthService;
        this.redisConnectionService = redisConnectionService;
    }




}
