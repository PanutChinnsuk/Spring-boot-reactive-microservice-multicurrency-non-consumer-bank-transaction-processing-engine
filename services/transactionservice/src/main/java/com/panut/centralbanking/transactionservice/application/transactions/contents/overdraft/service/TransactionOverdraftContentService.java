package com.panut.centralbanking.transactionservice.application.transactions.contents.overdraft.service;

import com.panut.centralbanking.transactionservice.application.transactions.contents.overdraft.TransactionOverdraftContentRepositoryManager;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.TransactionOverdraftContext;
import com.panut.centralbanking.transactionservice.infrastructure.model.Transaction;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionOverdraftContent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@Slf4j
public class TransactionOverdraftContentService {
    private final TransactionOverdraftContentRepositoryManager manager;

    public TransactionOverdraftContentService(TransactionOverdraftContentRepositoryManager manager) {
        this.manager = manager;
    }



    public Mono<Transaction> include(final TransactionOverdraftContext context,
                                                     final Transaction transaction) {
        return Flux.defer(() -> {
            if (!context.hasContents()) {
                log.info("transaction has overdraft context but no contents");
                return Flux.empty();
            }

            log.info("transaction has overdraft context, size: {}", context.getContents().size());

            return manager.saveAll(context.getContents()
                            .stream()
                            .map(ctn ->
                                    ctn.withTransactionId(transaction.getId()))
                            .toList()
                    )
                    .doOnNext(a ->
                            log.info("Included overdraft content, of transaction id, {}",
                                    a.getTransactionId()));

        }).then(Mono.just(transaction));
    }
}
