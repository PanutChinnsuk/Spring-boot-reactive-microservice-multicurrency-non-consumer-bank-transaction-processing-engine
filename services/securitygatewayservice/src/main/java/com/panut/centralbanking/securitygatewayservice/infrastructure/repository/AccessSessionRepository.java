package com.panut.centralbanking.securitygatewayservice.infrastructure.repository;


import com.panut.centralbanking.securitygatewayservice.infrastructure.model.AccessSession;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface AccessSessionRepository extends
        ReactiveCrudRepository<AccessSession, String> {
}
