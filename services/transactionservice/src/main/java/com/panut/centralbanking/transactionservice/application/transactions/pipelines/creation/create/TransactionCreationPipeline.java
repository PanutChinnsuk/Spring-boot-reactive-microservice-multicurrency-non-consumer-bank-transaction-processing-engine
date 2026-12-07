package com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.create;

import com.panut.centralbanking.transactionservice.application.transactions.contents.multicurrency.service.TransactionMultiCurrencyContentService;
import com.panut.centralbanking.transactionservice.application.transactions.contents.multifx.service.TransactionMultiFxContentService;
import com.panut.centralbanking.transactionservice.application.transactions.contents.multifxdirection.service.TransactionMultiFxDirectionContentService;
import com.panut.centralbanking.transactionservice.application.transactions.contents.overdraft.service.TransactionOverdraftContentService;
import com.panut.centralbanking.transactionservice.application.transactions.line.service.TransactionLineCreateService;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.post.PostTransactionRegisterData;
import com.panut.centralbanking.transactionservice.application.transactions.profile.service.TransactionProfileCreateService;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.TransactionCreateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

@Component
@Slf4j
@Transactional(propagation = Propagation.REQUIRED)
public class TransactionCreationPipeline {
    private final TransactionCreateService transactionCreateService;
    private final TransactionProfileCreateService transactionProfileCreateService;
    private final TransactionLineCreateService transactionLineCreateService;
    private final TransactionMultiFxContentService multiFxContentService;
    private final TransactionMultiFxDirectionContentService multiFxDirectionContentService;
    private final TransactionOverdraftContentService overdraftContentService;
    private final TransactionMultiCurrencyContentService multiCurrencyContentService;


    public TransactionCreationPipeline(TransactionCreateService transactionCreateService,
                                       TransactionProfileCreateService transactionProfileCreateService,
                                       TransactionLineCreateService transactionLineCreateService,
                                       TransactionMultiFxContentService multiFxContentService,
                                       TransactionMultiFxDirectionContentService multiFxDirectionContentService,
                                       TransactionOverdraftContentService overdraftContentService,
                                       TransactionMultiCurrencyContentService multiCurrencyContentService) {
        this.transactionCreateService = transactionCreateService;
        this.transactionProfileCreateService = transactionProfileCreateService;
        this.transactionLineCreateService = transactionLineCreateService;
        this.multiFxContentService = multiFxContentService;
        this.multiFxDirectionContentService = multiFxDirectionContentService;
        this.overdraftContentService = overdraftContentService;
        this.multiCurrencyContentService = multiCurrencyContentService;
    }


    public Mono<TransactionCreationPipelineResult> create(final PostTransactionRegisterData data) {
        return transactionCreateService.createTransaction(data.getTransactionType())
                .doOnNext(a -> log.info("Created transaction model."))
                .flatMap(transaction -> new CreationPipelineChain().transaction(transaction))
                .doOnNext(a -> log.info("Transaction model to CreationPipelineChain."))
                .flatMap(chain -> transactionProfileCreateService
                        .createProfile(chain.getTransaction().getId(),
                                data.getFxDirection(),
                                data.getFxRateId(),
                                data.getPossbileTransactionReversalContext())
                        .flatMap(profile -> chain.transactionProfile(profile))
                        .doOnNext(a -> log.info("Transaction profile to chain."))
                )
                .doOnNext(a -> log.info("Created transaction profile."))
                .flatMap(chain -> transactionLineCreateService
                        .createLinesV2(chain.getTransaction(),
                                data.getLineDatas())
                        .flatMap(lines -> chain.transactionLines(lines))
                        .doOnNext(a -> log.info("Transaction lines to chain."))
                )
                .flatMap(chain -> {
                    if (data.getPossibleTransactionMultiFxContext() == null)
                        return Mono.just(chain);

                    var context = data.getPossibleTransactionMultiFxContext();
                    var transaction = chain.getTransaction();
                    log.info("Transaction has TransactionMultiFxContext");
                    return multiFxContentService.include(context, transaction)
                            .then(multiFxDirectionContentService
                                    .trackDirections(context, transaction))
                            .thenReturn(chain);
                })
                .flatMap(chain -> {
                    if (data.getPossibleTransactionOverdraftContext() == null)
                        return Mono.just(chain);

                    var context = data.getPossibleTransactionOverdraftContext();
                    return overdraftContentService.include(context, chain.getTransaction())
                            .thenReturn(chain);
                })
                .flatMap(chain -> {
                    if (data.getPossibleTransactionMultiCurrencyContext() == null)
                        return Mono.just(chain);

                    var context = data.getPossibleTransactionMultiCurrencyContext();
                    return multiCurrencyContentService.include(context, chain.getTransaction())
                            .thenReturn(chain);
                })
                .doOnNext(a -> log.info("Created transaction lines."))
                .map(chain -> new TransactionCreationPipelineResult()
                        .transaction(chain.getTransaction())
                        .transactionProfile(chain.getTransactionProfile())
                        .transactionLines(chain.getTransactionLines())
                );
    }
}
