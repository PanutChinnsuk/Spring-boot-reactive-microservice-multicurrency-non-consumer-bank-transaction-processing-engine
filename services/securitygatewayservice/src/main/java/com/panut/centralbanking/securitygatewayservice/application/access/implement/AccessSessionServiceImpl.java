package com.panut.centralbanking.securitygatewayservice.application.access.implement;

import com.panut.centralbanking.securitygatewayservice.api.service.request.CreateAccessRequest;
import com.panut.centralbanking.securitygatewayservice.api.service.response.CreateAccessResponse;
import com.panut.centralbanking.securitygatewayservice.application.access.AccessSessionRepositoryManager;
import com.panut.centralbanking.securitygatewayservice.application.access.service.AccessSessionService;
import com.panut.centralbanking.securitygatewayservice.infrastructure.jwt.JwtService;
import com.panut.centralbanking.securitygatewayservice.infrastructure.jwt.property.AccessProperty;
import com.panut.centralbanking.securitygatewayservice.infrastructure.model.AccessSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@Slf4j
@Transactional(propagation = Propagation.REQUIRED)
public class AccessSessionServiceImpl implements AccessSessionService {
    private final AccessSessionRepositoryManager manager;
    private final AccessProperty property;
    private final JwtService jwtService;

    public AccessSessionServiceImpl(AccessSessionRepositoryManager manager,
                                    AccessProperty property,
                                    JwtService jwtService) {
        this.manager = manager;
        this.property = property;
        this.jwtService = jwtService;
    }

    @Override
    public Mono<CreateAccessResponse> createAccess(final CreateAccessRequest r) {
        return Mono.defer(() -> {
            var expiry = property.getExpiry();

            return manager.save(AccessSession.builder()
                            .userId(r.getUserId())
                            .expiresAt(expiry.server())
                            .build())
                    .doOnNext(a -> log.info("created server access"))
                    .flatMap(access ->
                            jwtService.createAccess(access, r, expiry));
                })
                .doOnNext(token -> log.info("created token"))
                .map(token ->
                        new CreateAccessResponse(token))
                .doOnSuccess(a ->
                        log.info("Successfully created access session."))
                .doOnError(err ->
                        log.error("Failed to create access session, {}",
                                err.getLocalizedMessage()));



    }
}
