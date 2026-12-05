package com.panut.centralbanking.transactionservice.infrastructure.repository;

import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxDirectionContent;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface TransactionMultiFxDirectionContentRepository
extends ReactiveCrudRepository<TransactionMultiFxDirectionContent, String> {


    Flux<TransactionMultiFxDirectionContent> findByTransactionId(String transactionId);



    Mono<TransactionMultiFxDirectionContent> findByTransactionIdAndTransactionLineId(
            String transactionId,
            String transactionLineId
    );
}
