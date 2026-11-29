package com.panut.centralbanking.securitygatewayservice.testrepository;


import com.panut.centralbanking.securitygatewayservice.infrastructure.model.AccessSession;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface AccessSessionTestRepository extends
        ReactiveCrudRepository<AccessSession, String> {

    Mono<AccessSession> findByUserId(String userId);

    Mono<Void> deleteByUserId(String userId);
}
