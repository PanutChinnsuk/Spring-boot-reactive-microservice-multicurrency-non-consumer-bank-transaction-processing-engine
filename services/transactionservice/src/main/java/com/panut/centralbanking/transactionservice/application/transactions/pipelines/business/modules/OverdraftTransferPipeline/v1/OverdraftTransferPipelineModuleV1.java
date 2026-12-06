package com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.OverdraftTransferPipeline.v1;

import com.panut.centralbanking.appcore.util.ListValues;
import com.panut.centralbanking.transactionservice.api.service.account.response.GetAccountsInfoForTransactionResponse;
import com.panut.centralbanking.transactionservice.api.service.fxRate.FxRateServiceController;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.FxRateGetByIdRequest;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.FxRateGetLatestRequest;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateGetResponse;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateMultiGetResponse;
import com.panut.centralbanking.transactionservice.api.service.internalaccount.InternalAccountQueryServiceController;
import com.panut.centralbanking.transactionservice.api.service.internalaccount.response.GetFxInternalAccountResponse;
import com.panut.centralbanking.transactionservice.application.calculations.conversions.FxRateCurrencyConversion;
import com.panut.centralbanking.transactionservice.application.ledgeraccount.query.LedgerAccountQuery;
import com.panut.centralbanking.transactionservice.application.transactions.contents.multifxdirection.query.TransactionMultiFxDirectionContentQuery;
import com.panut.centralbanking.transactionservice.application.transactions.contents.overdraft.query.TransactionOverdraftContentQuery;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.OverdraftTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.TransactionRegisterPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.TransactionOverdraftContext;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.AccountData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.FxRateData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.PreTransactionRegisterData;
import com.panut.centralbanking.transactionservice.application.transactions.profile.query.TransactionProfileQuery;
import com.panut.centralbanking.transactionservice.core.FxDirection;
import com.panut.centralbanking.transactionservice.core.TransactionLineDirection;
import com.panut.centralbanking.transactionservice.core.TransactionType;
import com.panut.centralbanking.transactionservice.infrastructure.model.Transaction;
import com.panut.centralbanking.transactionservice.infrastructure.model.TransactionProfile;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxDirectionContent;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionOverdraftContent;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
class OverdraftTransferChain {
    private String ledgerAccountId;
    private FxRateGetResponse possibleLatestConversion;
    private TransactionProfile possibleOfTransaction;
    private TransactionMultiFxDirectionContent possibleFxDirectionContent;
    private GetFxInternalAccountResponse possibleClearingAccounts;


    public Mono<OverdraftTransferChain> ledgerAccountId(final String ledgerAccountId) {
        return Mono.defer(() -> {
            this.ledgerAccountId = ledgerAccountId;

            return Mono.just(this);
        });
    }

    public Mono<OverdraftTransferChain> latestConversion(final FxRateGetResponse latestConversion) {
        return Mono.defer(() -> {
            this.possibleLatestConversion = latestConversion;

            return Mono.just(this);
        });
    }

    public Mono<OverdraftTransferChain> transaction(final TransactionProfile transaction) {
        return Mono.defer(() -> {
            this.possibleOfTransaction = transaction;

            return Mono.just(this);
        });
    }

    public Mono<OverdraftTransferChain> fxDirectionContent(
            final TransactionMultiFxDirectionContent fxDirectionContent) {
        return Mono.defer(() -> {
            this.possibleFxDirectionContent = fxDirectionContent;

            return Mono.just(this);
        });
    }

    public Mono<OverdraftTransferChain> possibleClearingAccounts(
            final GetFxInternalAccountResponse clearingAccounts) {
        return Mono.defer(() -> {
            this.possibleClearingAccounts = clearingAccounts;

            return Mono.just(this);
        });
    }


    public boolean hasTransaction() {
        return this.possibleOfTransaction != null;
    }

    public boolean hasMultiFxDirection() {
        return this.possibleFxDirectionContent != null;
    }

    public boolean hasLatestConversion() {
        return this.possibleLatestConversion != null;
    }
}

@Slf4j
@Component
public class OverdraftTransferPipelineModuleV1 {
    private final TransactionOverdraftContentQuery overdraftContentQuery;
    private final TransactionRegisterPipeline registerPipeline;
    private final FxRateServiceController fxRateServiceController;
    private final TransactionProfileQuery transactionProfileQuery;
    private final LedgerAccountQuery ledgerAccountQuery;
    private final TransactionMultiFxDirectionContentQuery fxDirectionContentQuery;
    private final InternalAccountQueryServiceController internalAccountServiceController;

    public OverdraftTransferPipelineModuleV1(TransactionOverdraftContentQuery overdraftContentQuery,
                                             TransactionRegisterPipeline registerPipeline,
                                             FxRateServiceController fxRateServiceController,
                                             TransactionProfileQuery transactionProfileQuery,
                                             LedgerAccountQuery ledgerAccountQuery,
                                             TransactionMultiFxDirectionContentQuery fxDirectionContentQuery,
                                             InternalAccountQueryServiceController internalAccountServiceController) {
        this.overdraftContentQuery = overdraftContentQuery;
        this.registerPipeline = registerPipeline;
        this.fxRateServiceController = fxRateServiceController;
        this.transactionProfileQuery = transactionProfileQuery;
        this.ledgerAccountQuery = ledgerAccountQuery;
        this.fxDirectionContentQuery = fxDirectionContentQuery;
        this.internalAccountServiceController = internalAccountServiceController;
    }


    public Mono<TransactionCreationPipelineResult> transferOverdraft(final OverdraftTransferData data,
                                                                     final GetAccountsInfoForTransactionResponse accountsInfo) {
        return Mono.just(new OverdraftTransferChain())
                .flatMap(chain -> {
                    if (data.hasOfTransactionId())
                        return transactionProfileQuery
                                .findTransactionProfileById(data.getPossibleOfTransactionId())
                                .flatMap(chain::transaction)
                                .doOnNext(a ->
                                        log.info("has ofTransactionId, put transaction profile " +
                                                "into chain"));

                    return Mono.just(chain);
                })
                .flatMap(chain -> {
                   var requiredFxRate = accountsInfo.requiredFxRate();

                    log.info("chain required fx rate? {}", requiredFxRate);
                    if (!requiredFxRate)
                       return Mono.just(chain);

                    var forCurrency = accountsInfo.getAccount(data.getFromAccountId())
                            .getAccountCurrency();
                    log.info("getting latest fx conversion for currency: {}", forCurrency);



                    return Mono.just(chain.hasTransaction())
                            .flatMap(has -> {
                                var fxRateId = chain.getPossibleOfTransaction()
                                        .getFxRateId();

                                if (has && fxRateId != null)
                                    return fxRateServiceController
                                            .getById(new FxRateGetByIdRequest(fxRateId));

                                var request = FxRateGetLatestRequest.withDefault(forCurrency);
                                return fxRateServiceController
                                        .getLatestFxRate(request);
                            })
                            .flatMap(chain::latestConversion)
                            .doOnError(a ->
                                    log.info("required fx rate, put latest conversion " +
                                            "into chain"))
                            .flatMap(overdraftChain ->
                                    internalAccountServiceController.getFxInternalAccounts()
                                            .flatMap(overdraftChain::possibleClearingAccounts)
                            )
                            .doOnError(a ->
                                    log.info("required fx rate, put clearing internal accounts " +
                                            "into chain"));
                })
                .flatMap(chain -> ledgerAccountQuery
                        .findIdGeneric(data.getLedgerCode().getValue())
                        .flatMap(chain::ledgerAccountId)
                )
                .flatMap(chain -> {
                    if (data.hasTransactionLinePinPoint())
                        return fxDirectionContentQuery
                                .getWithLine(data.getPossibleTransactionLineId())
                                .flatMap(chain::fxDirectionContent)
                                .doOnNext(a ->
                                        log.info("data provided multi fx direction " +
                                                "identity, put direction into chain for multi fx"));

                    return Mono.just(chain);
                })
                .flatMap(chain -> {
                    List<AccountData> accountDatas = new ArrayList<>();
                    var ledgerAccountId = chain.getLedgerAccountId();



                    var collectorAccount = accountsInfo
                            .getAccount(data.getCollectorAccountId());
                    var fromAccount = accountsInfo
                            .getAccount(data.getFromAccountId());



                    var originalAmount = data.getAmount();
                    BigDecimal modifyingAmount = data.getAmount();


                    var fxRateData = FxRateData.empty();

                    if (!fromAccount.isBaseCurrency()) {
                        var fxDirection = FxDirection.TREASURY;

                        if (chain.hasTransaction())
                            fxDirection = chain.getPossibleOfTransaction().getFxDirection();

                        //Mandatory
                        var latestConversion = chain.getPossibleLatestConversion();

                        if (fxDirection.MULTI() || chain.hasMultiFxDirection()) {
                            var fromMultiDirection = chain.getPossibleFxDirectionContent()
                                    .getFxDirection();


                            modifyingAmount = FxRateCurrencyConversion
                                    .V1
                                    .divide(modifyingAmount, latestConversion, fromMultiDirection);
                        }else {
                            modifyingAmount = FxRateCurrencyConversion
                                    .V1
                                    .divide(modifyingAmount, latestConversion, fxDirection
                                    );
                        }


                        fxRateData = FxRateData.empty(fxDirection);
                        var clearing = chain.getPossibleClearingAccounts()
                                .getFxClearingInternalAccountId();

                        accountDatas.add(AccountData.V1
                                .defaultValue(clearing, originalAmount, modifyingAmount,
                                        ledgerAccountId,
                                        TransactionLineDirection.CLEARING_DEBIT));
                        accountDatas.add(AccountData.V1
                                .defaultValue(clearing, originalAmount, originalAmount,
                                        ledgerAccountId,
                                        TransactionLineDirection.CLEARING_CREDIT));
                    }


                    var fromAccoutData = AccountData
                            .V1
                            .accountData(fromAccount, originalAmount, modifyingAmount,
                                    ledgerAccountId, TransactionLineDirection.DEBIT_OVERDRAFT);
                    var collector = AccountData
                            .V1
                            .linearCredit(collectorAccount, modifyingAmount, ledgerAccountId);
                    accountDatas.add(collector);
                    accountDatas.add(fromAccoutData);


                    var registerData = new PreTransactionRegisterData(
                             TransactionType.OVERDRAFT_PAYMENT,
                             accountDatas, fxRateData
                     ).withTransactionOverdraftContext(toOverdraftContext(data));

                    return registerPipeline.register(registerData);
                });

    }

    private TransactionOverdraftContext toOverdraftContext(
            final OverdraftTransferData data
    ) {
        if (data.hasOfOverdraftedIds()) {
            var contents = data.getPossibleOfOverdraftedIds()
                    .stream().map(id -> TransactionOverdraftContent
                            .builder()
                            .overdraftId(id)
                            .build())
                    .toList();

            return new TransactionOverdraftContext(contents);
        }



        return new TransactionOverdraftContext();
    }


}
