package com.panut.centralbanking.transactionservice.application.transactions.pipelines.manage.repository;

import com.panut.centralbanking.transactionservice.application.events.balancechange.ChangingBalance;
import com.panut.centralbanking.transactionservice.application.ledgeraccount.query.LedgerAccountQuery;
import com.panut.centralbanking.transactionservice.application.transactions.contents.multifx.query.TransactionMultiFxContentQuery;
import com.panut.centralbanking.transactionservice.application.transactions.contents.multifxdirection.query.TransactionMultiFxDirectionContentQuery;
import com.panut.centralbanking.transactionservice.application.transactions.contents.overdraft.query.TransactionOverdraftContentQuery;
import com.panut.centralbanking.transactionservice.application.transactions.line.query.TransactionLineQuery;
import com.panut.centralbanking.transactionservice.application.transactions.profile.query.TransactionProfileQuery;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.query.TransactionQuery;
import com.panut.centralbanking.transactionservice.core.LedgerType;
import com.panut.centralbanking.transactionservice.core.TransactionStatus;
import com.panut.centralbanking.transactionservice.infrastructure.model.TransactionLine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


import java.util.Map;
import java.util.stream.Collectors;

@Component
@Slf4j
public class TransactionManagePipelineRepository {
    private final TransactionQuery transactionQuery;
    private final TransactionProfileQuery transactionProfileQuery;
    private final TransactionLineQuery transactionLineQuery;
    private final LedgerAccountQuery ledgerAccountQuery;
    private final TransactionOverdraftContentQuery overdraftContentQuery;
    private final TransactionMultiFxContentQuery multiFxContentQuery;
    private final TransactionMultiFxDirectionContentQuery multiFxDirectionContentQuery;

    public TransactionManagePipelineRepository(TransactionQuery transactionQuery,
                                               TransactionProfileQuery transactionProfileQuery,
                                               TransactionLineQuery transactionLineQuery,
                                               LedgerAccountQuery ledgerAccountQuery,
                                               TransactionOverdraftContentQuery overdraftContentQuery,
                                               TransactionMultiFxContentQuery multiFxContentQuery,
                                               TransactionMultiFxDirectionContentQuery multiFxDirectionContentQuery) {
        this.transactionQuery = transactionQuery;
        this.transactionProfileQuery = transactionProfileQuery;
        this.transactionLineQuery = transactionLineQuery;
        this.ledgerAccountQuery = ledgerAccountQuery;
        this.overdraftContentQuery = overdraftContentQuery;
        this.multiFxContentQuery = multiFxContentQuery;
        this.multiFxDirectionContentQuery = multiFxDirectionContentQuery;
    }


    public Mono<TransactionManageChain> justTransaction(
            final String transactionId,
            final TransactionStatus... expectedStatuses) {
        return transactionQuery.findById(transactionId, expectedStatuses)
                .doOnNext(a -> log.info("after find transaction with id and expectedStatus"))
                .flatMap(transaction -> new TransactionManageChain()
                        .transaction(transaction))
                .doOnNext(a -> log.info("start a transaction manage chain and " +
                        "put transaction into chain"))
                .flatMap(chain -> transactionProfileQuery
                        .findTransactionProfileById(transactionId)
                        .doOnNext(a -> log.info("after find transaction profile with " +
                                "previous transaction id"))
                        .flatMap(profile -> chain.transactionProfile(profile))
                        .doOnNext(a -> log.info("put transaction profile " +
                                "into chain"))
                );
    }



    public Mono<TransactionManageChain> fullTransaction(
            final String transactionId,
            final TransactionStatus... expectedStatuses) {
        return justTransaction(transactionId, expectedStatuses)
                .doOnNext(a -> log.info("called justTransaction for fullTransaction"))
                .flatMap(chain -> transactionLineQuery
                        .findTransactionLines(transactionId)
                        .doOnNext(a -> log.info("emits each transaction line (LAZY)"))
                        .as(chain::transactionLines)
                        .doOnNext(a -> log.info("put transaction lines (flux) " +
                                "into chain")
                        )
                )
                .flatMap(chain -> ledgerAccountQuery
                        .getLedgerTypeMapByTransactionId(transactionId)
                        .doOnNext(a -> log.info("get ledger type map"))
                        .flatMap(map -> chain.ledgerTypeMap(map))
                        .doOnNext(a -> log.info("put ledger type map into chain"))
                );
    }

    public Mono<TransactionManageChain> fullTransactionWithAllContents(
            final String transactionId,
            final TransactionStatus... expectedStatuses) {
        return fullTransaction(transactionId, expectedStatuses)
                .doOnNext(a ->
                        log.info("called fullTransaction for withContents"))
                .flatMap(chain -> overdraftContentQuery
                        .getFrom(transactionId)
                        .as(chain::overdraftContents)
                        .doOnNext(a ->
                                log.info("put overdraftContents into chain"))
                )
                .flatMap(chain -> multiFxContentQuery
                        .getFrom(transactionId)
                        .as(chain::multiFxContents)
                        .doOnNext(a ->
                                log.info("put multifx into chain"))
                )
                .flatMap(chain -> multiFxDirectionContentQuery
                        .getFrom(transactionId)
                        .as(chain::multiFxDirectionContents)
                        .doOnNext(a ->
                                log.info("put multifx direction into chain"))
                );
    }


}
