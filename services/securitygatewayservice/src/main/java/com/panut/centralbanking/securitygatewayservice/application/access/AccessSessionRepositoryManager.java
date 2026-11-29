package com.panut.centralbanking.securitygatewayservice.application.access;

import com.panut.centralbanking.securitygatewayservice.infrastructure.model.AccessSession;
import com.panut.centralbanking.securitygatewayservice.infrastructure.repository.AccessSessionRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class AccessSessionRepositoryManager {
    private final AccessSessionRepository accessSessionRepository;

    public AccessSessionRepositoryManager(AccessSessionRepository accessSessionRepository) {
        this.accessSessionRepository = accessSessionRepository;
    }


    public Mono<AccessSession> save(final AccessSession accessSession) {
        return accessSessionRepository.save(accessSession);
    }
}
