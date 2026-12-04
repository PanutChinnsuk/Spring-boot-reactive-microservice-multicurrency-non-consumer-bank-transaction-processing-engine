package com.panut.centralbanking.securitygateway.infrastructure.security.access;

import com.panut.centralbanking.appcore.exceptions.Unauthorized;
import com.panut.centralbanking.appsecuritycore.usersecurity.context.UserPrincipal;
import com.panut.centralbanking.securitygateway.infrastructure.modelread.AccessSession;
import com.panut.centralbanking.securitygateway.infrastructure.modelread.AccessSessionRepository;
import com.panut.centralbanking.securitygateway.infrastructure.security.redis.service.RedisConnectionHealthService;
import com.panut.centralbanking.securitygateway.infrastructure.security.redis.service.RedisConnectionService;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;


@Getter
class ValidationChain {
    private UserPrincipal userPrincipal;
    private AccessSession accessSession;


    public ValidationChain userPrincipal(final UserPrincipal userPrincipal) {
        this.userPrincipal = userPrincipal;

        return this;
    }

    public ValidationChain accessSession(final AccessSession accessSession) {
        this.accessSession = accessSession;

        return this;
    }
}

@Slf4j
@Service
public class AccessService {
    private final ReactiveRedisTemplate<String, AccessSession> accessSessionTemplate;
    private final RedisConnectionHealthService redisConnectionHealthService;
    private final RedisConnectionService redisConnectionService;
    private final AccessSessionRepository accessSessionRepository;

    public AccessService(ReactiveRedisTemplate<String, AccessSession> accessSessionTemplate,
                         RedisConnectionHealthService redisConnectionHealthService,
                         RedisConnectionService redisConnectionService,
                         AccessSessionRepository accessSessionRepository) {
        this.accessSessionTemplate = accessSessionTemplate;
        this.redisConnectionHealthService = redisConnectionHealthService;
        this.redisConnectionService = redisConnectionService;
        this.accessSessionRepository = accessSessionRepository;
    }




    public Mono<AccessSession> validate() {
        return ReactiveSecurityContextHolder.getContext()
                .map(ctx -> {
                    var auth = ctx.getAuthentication();

                    if (auth == null || !auth.isAuthenticated())
                        throw new Unauthorized("Unauthorized user.");

                    var principal = auth.getPrincipal();

                    if (principal == null ||
                    !(principal instanceof UserPrincipal))
                        throw new Unauthorized("Unauthorized principal.");

                    return new ValidationChain().userPrincipal((UserPrincipal) principal);
                })
                .flatMap(chain -> {
                    var sessionId = chain.getUserPrincipal()
                            .getSessionId();
                    if (redisConnectionHealthService.isDuringConnectionFailure()) {
                        log.info("redis is during connection failure, returning from server right away");
                        return databaseSession(sessionId)
                                .map(chain::accessSession);
                    }

                    log.info("redis is not during connection failure, attempt to get from redis");
                    return redisConnectionService.get(sessionId,
                            accessSessionTemplate)
                            .switchIfEmpty(databaseSession(sessionId)
                                    .flatMap(accessSession ->
                                            redisConnectionService.put(sessionId,
                                                    chain.getAccessSession(),
                                                    accessSessionTemplate)
                                                    .doOnNext(a ->
                                                            log.info("Attempted to reput " +
                                                                    "access session to redis."))
                                                    .thenReturn(accessSession)
                                    )
                            )
                            .map(chain::accessSession);
                })
                .map(chain -> {
                    var user = chain.getUserPrincipal();
                    var access = chain.getAccessSession();

                    return access.validated(user.getUserId(), user.getVersion());
                });

    }


    public Mono<AccessSession> databaseSession(final String sessionId) {
        return accessSessionRepository.getForValidation(sessionId);
    }

}
