package com.panut.centralbanking.transactionservice.application.transactions.contents.multicurrency.service;

import com.panut.centralbanking.transactionservice.application.transactions.contents.multicurrency.TransactionMultiCurrencyContentRepositoryManager;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.TransactionMultiCurrencyContext;
import com.panut.centralbanking.transactionservice.infrastructure.model.Transaction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@Slf4j
public class TransactionMultiCurrencyContentService {
    private final TransactionMultiCurrencyContentRepositoryManager manager;

    public TransactionMultiCurrencyContentService(TransactionMultiCurrencyContentRepositoryManager manager) {
        this.manager = manager;
    }



    public Mono<Transaction> include(final TransactionMultiCurrencyContext context,
                                     final Transaction transaction) {
        return Flux.defer(() -> {
            if (!context.hasContents()) {
                log.info("transaction has multi currency context but no contents");
                return Flux.empty();
            }

            log.info("transaction has multi currency context, size: {}", context.getContents().size());

            return manager.saveAll(context.getContents()
                            .stream()
                            .map(ctn ->
                                    ctn.withTransactionId(transaction.getId()))
                            .toList()
                    )
                    .doOnNext(a ->
                            log.info("Included multi currency content, from base, {}, to quote {}",
                                   a.getFromCurrency(), a.getToCurrency()));

        }).then(Mono.just(transaction));
    }
}
