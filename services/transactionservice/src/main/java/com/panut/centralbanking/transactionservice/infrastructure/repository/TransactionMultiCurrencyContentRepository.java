package com.panut.centralbanking.transactionservice.infrastructure.repository;

import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiCurrencyContent;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface TransactionMultiCurrencyContentRepository extends
        ReactiveCrudRepository<TransactionMultiCurrencyContent, String> {


    Flux<TransactionMultiCurrencyContent> findByTransactionId(String transactionId);

    @Query("""
            SELECT DISTINCT t.* FROM transaction_multi_currency_contents t
            WHERE t.transaction_id = :transactionId AND
            t.from_transaction_line_id = :fromTransactionLineId AND
            t.from_currency = :fromCurrency LIMIT 1
            """)
    Mono<TransactionMultiCurrencyContent> pinpointFromLine(
            @Param("transactionId") String transactionId,
            @Param("fromTransactionLineId") String transactionLineId,
            @Param("fromCurrency")CurrencyCode fromCurrency
            );


    @Query("""
            SELECT DISTINCT t.* FROM transaction_multi_currency_contents t
            WHERE t.transaction_id = :transactionId AND
            t.to_transaction_line_id = :toTransactionLineId AND
            t.to_currency = :toCurrency LIMIT 1
            """)
    Mono<TransactionMultiCurrencyContent> pinpointToLine(
            @Param("transactionId") String transactionId,
            @Param("toTransactionLineId") String transactionLineId,
            @Param("toCurrency")CurrencyCode toCurrency
    );


    @Query("""
            SELECT DISTINCT t.* FROM transaction_multi_currency_contents t
            WHERE t.transaction_id = :transactionId AND
            t.from_transaction_line_id = :fromTransactionLineId AND
            t.to_transaction_line_id = :toTransactionLineId AND
            t.from_currency = :baseCurrency LIMIT 1
            """)
    Mono<TransactionMultiCurrencyContent> pinpointMiddleMan(
            @Param("transactionId") String transactionId,
            @Param("fromTransactionLineId") String fromTransactionLineId,
            @Param("toTransactionLineId") String toTransactionLineId,
            @Param("baseCurrency")CurrencyCode baseCurrency
    );

}
