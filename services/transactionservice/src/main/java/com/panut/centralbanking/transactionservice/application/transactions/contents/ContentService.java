package com.panut.centralbanking.transactionservice.application.transactions.contents;


import com.panut.centralbanking.transactionservice.application.transactions.contents.multicurrency.query.TransactionMultiCurrencyContentQuery;
import com.panut.centralbanking.transactionservice.application.transactions.contents.multifx.query.TransactionMultiFxContentQuery;
import com.panut.centralbanking.transactionservice.application.transactions.contents.multifxdirection.query.TransactionMultiFxDirectionContentQuery;
import com.panut.centralbanking.transactionservice.application.transactions.contents.overdraft.query.TransactionOverdraftContentQuery;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.function.Function;

@Component
@Slf4j
public class ContentService {
    private final TransactionOverdraftContentQuery overdraftContentQuery;
    private final TransactionMultiCurrencyContentQuery multiCurrencyContentQuery;
    private final TransactionMultiFxContentQuery multiFxContentQuery;
    private final TransactionMultiFxDirectionContentQuery multiFxDirectionContentQuery;

    public ContentService(TransactionOverdraftContentQuery overdraftContentQuery,
                          TransactionMultiCurrencyContentQuery multiCurrencyContentQuery,
                          TransactionMultiFxContentQuery multiFxContentQuery,
                          TransactionMultiFxDirectionContentQuery multiFxDirectionContentQuery) {
        this.overdraftContentQuery = overdraftContentQuery;
        this.multiCurrencyContentQuery = multiCurrencyContentQuery;
        this.multiFxContentQuery = multiFxContentQuery;
        this.multiFxDirectionContentQuery = multiFxDirectionContentQuery;
    }


    public Mono<ContentResult> pull(final String transactionId) {
        return Mono.zip(
                overdraftContentQuery.getFrom(transactionId).collectList(),
                multiCurrencyContentQuery.getFrom(transactionId).collectMap(
                        ctn -> ctn.getFromTransactionLineId()
                        + ctn.getToTransactionLineId(),
                        Function.identity()
                ),


                multiFxContentQuery.getFrom(transactionId).collectList(),
                multiFxDirectionContentQuery.getFrom(transactionId).collectMap(
                        ctn -> ctn.getTransactionLineId(),
                        Function.identity())
                )
                .map(tuple -> {
                    var overdraft = tuple.getT1();
                    var multiCurrency = tuple.getT2();
                    var multiFx = tuple.getT3();
                    var multiFxDirection = tuple.getT4();



                    log.info("overdraft content pulled: {}", overdraft.size());
                    log.info("multiCurrency content pulled: {}", multiCurrency.size());
                    log.info("multiFx content pulled: {}", multiFx.size());
                    log.info("multiFxDirection content pulled: {}", multiFxDirection.size());

                    return new ContentResult(overdraft, multiCurrency,
                            multiFx, multiFxDirection);
                })
                .switchIfEmpty(Mono.just(new ContentResult()));
    }
}
