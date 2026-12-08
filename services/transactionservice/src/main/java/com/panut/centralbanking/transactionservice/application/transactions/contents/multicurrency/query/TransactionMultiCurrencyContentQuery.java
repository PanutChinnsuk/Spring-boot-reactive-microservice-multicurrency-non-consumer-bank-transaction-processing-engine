package com.panut.centralbanking.transactionservice.application.transactions.contents.multicurrency.query;


import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiCurrencyContent;
import com.panut.centralbanking.transactionservice.infrastructure.repository.TransactionMultiCurrencyContentRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class TransactionMultiCurrencyContentQuery {
    private final TransactionMultiCurrencyContentRepository repository;

    public TransactionMultiCurrencyContentQuery(TransactionMultiCurrencyContentRepository repository) {
        this.repository = repository;
    }


    public Mono<TransactionMultiCurrencyContent> pinpointFromLine(final String transactionId,
                                                              final String transactionLineId,
                                                              final CurrencyCode currencyCode) {
        return repository.pinpointFromLine(transactionId, transactionLineId,
                currencyCode);
    }


    public Mono<TransactionMultiCurrencyContent> pinpointToLine(final String transactionId,
                                                                  final String transactionLineId,
                                                                  final CurrencyCode currencyCode) {
        return repository.pinpointToLine(transactionId, transactionLineId,
                currencyCode);
    }

    public Mono<TransactionMultiCurrencyContent> pinpointMiddleMan(final String transactionId,
                                                                final String fromLineId,
                                                                final String toLineId,
                                                                final CurrencyCode currencyCode) {
        return repository.pinpointMiddleMan(transactionId, fromLineId, toLineId, currencyCode);
    }

    public Flux<TransactionMultiCurrencyContent> getFrom(final String transactionId) {
        return repository.findByTransactionId(transactionId);
    }



}
