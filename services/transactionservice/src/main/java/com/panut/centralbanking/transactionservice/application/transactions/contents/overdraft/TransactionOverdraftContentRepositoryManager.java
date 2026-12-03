package com.panut.centralbanking.transactionservice.application.transactions.contents.overdraft;

import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionOverdraftContent;
import com.panut.centralbanking.transactionservice.infrastructure.repository.TransactionOverdraftContentRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

@Component
public class TransactionOverdraftContentRepositoryManager {
    private final TransactionOverdraftContentRepository repository;

    public TransactionOverdraftContentRepositoryManager(TransactionOverdraftContentRepository repository) {
        this.repository = repository;
    }


    public Flux<TransactionOverdraftContent> saveAll(
            final Collection<TransactionOverdraftContent> contents) {
        return repository.saveAll(contents);
    }
}
