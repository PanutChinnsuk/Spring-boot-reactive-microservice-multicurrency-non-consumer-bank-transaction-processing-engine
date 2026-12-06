package com.panut.centralbanking.transactionservice.infrastructure.repository;

import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxDirectionContent;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface TransactionMultiFxDirectionContentRepository
extends ReactiveCrudRepository<TransactionMultiFxDirectionContent, String> {


    Flux<TransactionMultiFxDirectionContent> findByTransactionId(String transactionId);



    @Query("""
            SELECT t.* FROM transaction_multi_fx_direction_contents t
            JOIN transaction_lines tl 
            ON tl.account_id = :accountId AND
            tl.transaction_id = t.transaction_id AND
            tl.id = :transactionLineId
            WHERE t.transaction_line_id = :transactionLineId
            """)
    Mono<TransactionMultiFxDirectionContent> pinpoint(
            @Param("accountId") String accountId,
            @Param("transactionLineId") String transactionLineId
    );
}
