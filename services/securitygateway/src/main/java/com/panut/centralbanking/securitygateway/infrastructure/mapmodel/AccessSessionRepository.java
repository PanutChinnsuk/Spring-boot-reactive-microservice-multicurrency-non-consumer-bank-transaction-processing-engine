package com.panut.centralbanking.securitygateway.infrastructure.mapmodel;



import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface AccessSessionRepository extends
        ReactiveCrudRepository<AccessSession, String> {
}
