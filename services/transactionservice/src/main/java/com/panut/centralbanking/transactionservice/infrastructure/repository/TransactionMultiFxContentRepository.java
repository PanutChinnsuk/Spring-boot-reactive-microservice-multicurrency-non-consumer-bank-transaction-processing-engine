package com.panut.centralbanking.transactionservice.infrastructure.repository;


import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxContent;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface TransactionMultiFxContentRepository extends
        ReactiveCrudRepository<TransactionMultiFxContent, String> {


    Flux<TransactionMultiFxContent> findByTransactionId(String transactionId);


    @Query("""
            SELECT t.* FROM transaction_multi_fx_contents t
            WHERE t.transaction_id = :transactionId AND
            t.base_currency = :baseCurrency AND
            t.quote_currency = :quoteCurrency
            """)
    Mono<TransactionMultiFxContent> pinpoint(
            @Param("transactionId") String transactionId,
            @Param("baseCurrency")CurrencyCode baseCurrency,
            @Param("quoteCurrency")CurrencyCode quoteCurrency);
}
