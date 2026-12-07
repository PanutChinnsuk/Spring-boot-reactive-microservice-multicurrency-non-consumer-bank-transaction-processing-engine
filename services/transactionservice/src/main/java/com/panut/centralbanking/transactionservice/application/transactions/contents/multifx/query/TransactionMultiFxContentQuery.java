package com.panut.centralbanking.transactionservice.application.transactions.contents.multifx.query;


import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxContent;
import com.panut.centralbanking.transactionservice.infrastructure.repository.TransactionMultiFxContentRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class TransactionMultiFxContentQuery {
    private final TransactionMultiFxContentRepository repository;

    public TransactionMultiFxContentQuery(TransactionMultiFxContentRepository repository) {
        this.repository = repository;
    }


    public Flux<TransactionMultiFxContent> getFrom(final String transactionId) {
        return repository.findByTransactionId(transactionId);
    }

    public Mono<TransactionMultiFxContent> pinpoint(final String transactionId,
                                                    final CurrencyCode baseCurrency,
                                                    final CurrencyCode quoteCurrency) {
        return repository.pinpoint(transactionId,
                baseCurrency, quoteCurrency);
    }
}
