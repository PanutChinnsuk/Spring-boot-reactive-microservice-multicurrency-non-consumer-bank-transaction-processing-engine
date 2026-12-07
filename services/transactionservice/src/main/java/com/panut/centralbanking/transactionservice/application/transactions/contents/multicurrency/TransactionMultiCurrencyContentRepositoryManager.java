package com.panut.centralbanking.transactionservice.application.transactions.contents.multicurrency;


import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiCurrencyContent;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxContent;
import com.panut.centralbanking.transactionservice.infrastructure.repository.TransactionMultiCurrencyContentRepository;
import com.panut.centralbanking.transactionservice.infrastructure.repository.TransactionMultiFxContentRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.Collection;

@Component
public class TransactionMultiCurrencyContentRepositoryManager {
    private final TransactionMultiCurrencyContentRepository repository;

    public TransactionMultiCurrencyContentRepositoryManager(TransactionMultiCurrencyContentRepository repository) {
        this.repository = repository;
    }


    public Flux<TransactionMultiCurrencyContent> saveAll(
            final Collection<TransactionMultiCurrencyContent> contents) {
        return repository.saveAll(contents);
    }
}
