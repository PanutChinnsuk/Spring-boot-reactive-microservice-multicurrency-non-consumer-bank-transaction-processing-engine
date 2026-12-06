package com.panut.centralbanking.transactionservice.application.transactions.contents.multifxdirection.query;

import com.panut.centralbanking.appcore.exceptions.NotFound;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxDirectionContent;
import com.panut.centralbanking.transactionservice.infrastructure.repository.TransactionMultiFxDirectionContentRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class TransactionMultiFxDirectionContentQuery {
    private final TransactionMultiFxDirectionContentRepository repository;

    public TransactionMultiFxDirectionContentQuery(TransactionMultiFxDirectionContentRepository repository) {
        this.repository = repository;
    }


    public Flux<TransactionMultiFxDirectionContent> getFrom(final String transactionId) {
        return repository.findByTransactionId(transactionId);
    }

    public Mono<TransactionMultiFxDirectionContent> getWithLine(final String accountId,
                                                                final String transactionLineId) {
        return repository.pinpoint(accountId, transactionLineId)
                .switchIfEmpty(Mono.error(
                        () -> new NotFound("Provided transaction line id to pinpoint but " +
                                "not found.")
                ));
    }
}
