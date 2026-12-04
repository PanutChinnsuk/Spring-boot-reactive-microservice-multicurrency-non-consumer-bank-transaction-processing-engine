package com.panut.centralbanking.transactionservice.application.transactions.pipelines.manage.copy;

import com.panut.centralbanking.appcore.exceptions.CriticalFailureException;
import com.panut.centralbanking.transactionservice.application.events.balancechange.service.BalanceChangeEventService;
import com.panut.centralbanking.transactionservice.application.transactions.contents.multifx.query.TransactionMultiFxContentQuery;
import com.panut.centralbanking.transactionservice.application.transactions.contents.multifx.service.TransactionMultiFxContentService;
import com.panut.centralbanking.transactionservice.application.transactions.contents.multifxdirection.query.TransactionMultiFxDirectionContentQuery;
import com.panut.centralbanking.transactionservice.application.transactions.contents.overdraft.query.TransactionOverdraftContentQuery;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.TransactionRegisterPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.TransactionMultiFxContext;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.TransactionOverdraftContext;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.TransactionReversalContext;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.AccountData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.FxRateData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.PreTransactionRegisterData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.manage.repository.TransactionManageChain;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.manage.repository.TransactionManagePipelineRepository;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.TransactionRepositoryManager;
import com.panut.centralbanking.transactionservice.core.TransactionStatus;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxContent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.function.Function;

@Slf4j
@Component
public class TransactionCopyPipeline {
    private final TransactionManagePipelineRepository repository;
    private final TransactionRepositoryManager manager;
    private final BalanceChangeEventService eventService;
    private final TransactionRegisterPipeline registerPipeline;
    private final TransactionOverdraftContentQuery overdraftContentQuery;
    private final TransactionMultiFxContentQuery multiFxContentQuery;
    private final TransactionMultiFxDirectionContentQuery multiFxDirectionContentQuery;

    public TransactionCopyPipeline(TransactionManagePipelineRepository repository,
                                   TransactionRepositoryManager manager,
                                   BalanceChangeEventService eventService,
                                   TransactionRegisterPipeline registerPipeline,
                                   TransactionOverdraftContentQuery overdraftContentQuery,
                                   TransactionMultiFxContentQuery multiFxContentQuery,
                                   TransactionMultiFxDirectionContentQuery multiFxDirectionContentQuery) {
        this.repository = repository;
        this.manager = manager;
        this.eventService = eventService;
        this.registerPipeline = registerPipeline;
        this.overdraftContentQuery = overdraftContentQuery;
        this.multiFxContentQuery = multiFxContentQuery;
        this.multiFxDirectionContentQuery = multiFxDirectionContentQuery;
    }


    //SELF REMINDER>>> CONSIDER TO QUERY CONTENTS BASED ON TRANSACTION TYPES AND CASE CHECKS
    //IN THE FUTURE IF PERFORMANCE IS REQUIREDDDDDD
    private Mono<TransactionCreationPipelineResult> copy(final TransactionManageChain manageChain,
                                                        final String transactionId) {
        return Mono.zip(
                manageChain.getTransactionLines().collectList()
                        .doOnNext(a -> log.info("get lines")),
                overdraftContentQuery.getFrom(transactionId).collectList()
                        .doOnNext(a -> log.info("get overdrafts")),
                multiFxContentQuery.getFrom(transactionId).collectList()
                        .doOnNext(a -> log.info("get multi fx")),
                multiFxDirectionContentQuery.getFrom(transactionId).collectMap(
                        ctn -> ctn.getTransactionLineId(),
                        Function.identity())
                        .doOnNext(a -> log.info("get multi fx directions"))
                )
                .flatMap(tuple -> {
                    var transaction = manageChain.getTransaction();
                    var profile = manageChain.getTransactionProfile();
                    var modifyingMultiFxDirections = tuple.getT4();



                    List<AccountData> copied = tuple.getT1()
                            .stream()
                            .map(line -> {
                                var lineId = line.getId();
                                var copiedData = AccountData.copy(line);
                                var directionContent = modifyingMultiFxDirections.get(lineId);
                                if (directionContent != null) {
                                    log.info("directionContent, old line id, {}",
                                            directionContent.getTransactionLineId());
                                    directionContent
                                            .withTransactionLineId(copiedData.getObjectIdentity());

                                    log.info("directionContent, new line id, {}",
                                            directionContent.getTransactionLineId());
                                    modifyingMultiFxDirections.put(lineId, directionContent);
                                }

                                return copiedData;
                            }).toList();

                    var overdraftContext = new TransactionOverdraftContext(
                            tuple.getT2()
                    );

                    var multiFxContext = new TransactionMultiFxContext(
                            tuple.getT3(),
                            modifyingMultiFxDirections.values().stream().toList()
                    );

                    var reversalContext = new TransactionReversalContext(
                            profile.getReversedOfTransactionId()
                    );

                    var fxDirection = profile.getFxDirection();
                    var fxRateData = FxRateData.empty(fxDirection)
                            .withId(profile.getFxRateId());

                    log.info("overdraftContext, has {}, size {}", overdraftContext.hasContents(),
                            overdraftContext.getContents().size());
                    log.info("multiFxContext, has {}, fxs {}, directions {}", multiFxContext.hasContents(),
                            multiFxContext.getContents().size(), multiFxContext.getDirectionContents().size());
                    log.info("reversalContext transaction id {}", reversalContext.getOfTransactionId());
                    log.info("fxRateData, direction {}, with fx rate id {}", fxRateData.getFxDirection(),
                            fxRateData.getFxRateId());

                    var registerData = new PreTransactionRegisterData(
                            transaction.getTransactionType(),
                            copied,
                            fxRateData)
                            .withTransactionReversalContext(reversalContext)
                            .withTransactionMultiFxContext(multiFxContext)
                            .withTransactionOverdraftContext(overdraftContext);

                    return registerPipeline.register(registerData);
                });

    }

    public Mono<TransactionCreationPipelineResult> copyTransaction(final String transactionId) {
        return repository
                .fullTransaction(transactionId, TransactionStatus.values())
                .doOnNext(a -> log.info("get full transaction"))
                .flatMap(chain -> copy(chain, transactionId));
    }
}
