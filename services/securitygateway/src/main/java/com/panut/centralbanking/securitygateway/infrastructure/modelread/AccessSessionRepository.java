package com.panut.centralbanking.securitygateway.infrastructure.modelread;



import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface AccessSessionRepository extends
        ReactiveCrudRepository<AccessSession, String> {


    @Query("""
            SELECT s.* FROM security_access_sessions s 
            WHERE s.id = :sessionId
            """)
    Mono<AccessSession> getForValidation(@Param("sessionId") String sessionId);
}
