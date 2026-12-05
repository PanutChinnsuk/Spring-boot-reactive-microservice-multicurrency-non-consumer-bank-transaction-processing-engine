package com.panut.centralbanking.transactionservice.application.transactions.pipelines.business;

import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.api.service.account.AccountServiceController;
import com.panut.centralbanking.transactionservice.api.service.account.request.GetAccountsInfoForTransactionRequest;
import com.panut.centralbanking.transactionservice.api.service.fxRate.FxRateServiceController;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.OverdraftTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.OverdraftTransferPipeline.v1.OverdraftTransferPipelineModuleV1;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class OverdraftTransferPipeline {
    private final AccountServiceController accountServiceController;
    private final OverdraftTransferPipelineModuleV1 v1Module;

    public OverdraftTransferPipeline(AccountServiceController accountServiceController,
                                     OverdraftTransferPipelineModuleV1 v1Module) {
        this.accountServiceController = accountServiceController;
        this.v1Module = v1Module;
    }


    public Mono<TransactionCreationPipelineResult> transferOverdraft(
            final OverdraftTransferData data) {
        return accountServiceController.getAccountsInfoForTransaction(
                new GetAccountsInfoForTransactionRequest(data.asAccountIds()))
                .doOnNext(a -> log.info("get accounts info"))
                .map(info -> info.compact()
                        .expectedSize(data.getFixedSize())
                        .expectedNonInternalSize(data.getFixedNonInternalSize())
                        .expectedInternalSize(data.getFixedInternalSize())
                        .expectedAllAccountStatusActive()
                        .expectedBaseCurrencyInternalAccounts())
                .map(info -> {
                    info.getAccount(data.getFromAccountId()).notExpectedAccountBaseCurrency();

                    return info;
                })
                .flatMap(info ->
                        v1Module.transferOverdraft(data, info))
                .doOnSuccess(a ->
                        log.info("Successfully transfer overdrafted"))
                .doOnError(err ->
                        log.info("Failed to transfer overdrafted, {}",
                                err.getLocalizedMessage()));

    }
}
