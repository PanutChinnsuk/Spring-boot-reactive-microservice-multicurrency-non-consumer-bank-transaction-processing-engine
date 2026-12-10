package com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.OverdraftTransferPipeline.v1;

import com.panut.centralbanking.appcore.util.ListValues;
import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.api.service.account.response.GetAccountsInfoForTransactionResponse;
import com.panut.centralbanking.transactionservice.api.service.fxRate.FxRateServiceController;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.FxRateGetByIdRequest;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.FxRateGetLatestRequest;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.FxRateMultiGetLatestRequest;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateGetResponse;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateMultiGetResponse;
import com.panut.centralbanking.transactionservice.api.service.internalaccount.InternalAccountQueryServiceController;
import com.panut.centralbanking.transactionservice.api.service.internalaccount.response.GetFxInternalAccountResponse;
import com.panut.centralbanking.transactionservice.application.calculations.conversions.FxRateCurrencyConversion;
import com.panut.centralbanking.transactionservice.application.ledgeraccount.query.LedgerAccountQuery;
import com.panut.centralbanking.transactionservice.application.transactions.contents.multicurrency.query.TransactionMultiCurrencyContentQuery;
import com.panut.centralbanking.transactionservice.application.transactions.contents.multifx.query.TransactionMultiFxContentQuery;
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
import com.panut.centralbanking.transactionservice.application.transactions.transaction.query.TransactionQuery;
import com.panut.centralbanking.transactionservice.core.FxDirection;
import com.panut.centralbanking.transactionservice.core.TransactionLineDirection;
import com.panut.centralbanking.transactionservice.core.TransactionType;
import com.panut.centralbanking.transactionservice.infrastructure.model.Transaction;
import com.panut.centralbanking.transactionservice.infrastructure.model.TransactionProfile;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiCurrencyContent;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxContent;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxDirectionContent;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionOverdraftContent;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Getter
class OverdraftTransferChain {
    private String ledgerAccountId;
    private FxRateGetResponse possibleLatestConversion;
    private TransactionProfile possibleOfTransaction;
    private TransactionMultiFxDirectionContent possibleFxDirectionContent;
    private GetFxInternalAccountResponse possibleClearingAccounts;
    private Map<CurrencyCode, TransactionMultiFxContent> possibleMultiFxContentMap;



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
    private final TransactionMultiFxContentQuery fxContentQuery;
    private final TransactionMultiCurrencyContentQuery multiCurrencyContentQuery;
    private final TransactionQuery transactionQuery;

    public OverdraftTransferPipelineModuleV1(TransactionOverdraftContentQuery overdraftContentQuery,
                                             TransactionRegisterPipeline registerPipeline,
                                             FxRateServiceController fxRateServiceController,
                                             TransactionProfileQuery transactionProfileQuery,
                                             LedgerAccountQuery ledgerAccountQuery,
                                             TransactionMultiFxDirectionContentQuery fxDirectionContentQuery,
                                             InternalAccountQueryServiceController internalAccountServiceController,
                                             TransactionMultiFxContentQuery fxContentQuery,
                                             TransactionMultiCurrencyContentQuery multiCurrencyContentQuery,
                                             TransactionQuery transactionQuery) {
        this.overdraftContentQuery = overdraftContentQuery;
        this.registerPipeline = registerPipeline;
        this.fxRateServiceController = fxRateServiceController;
        this.transactionProfileQuery = transactionProfileQuery;
        this.ledgerAccountQuery = ledgerAccountQuery;
        this.fxDirectionContentQuery = fxDirectionContentQuery;
        this.internalAccountServiceController = internalAccountServiceController;
        this.fxContentQuery = fxContentQuery;
        this.multiCurrencyContentQuery = multiCurrencyContentQuery;
        this.transactionQuery = transactionQuery;

    }


    public Mono<TransactionCreationPipelineResult> transferOverdraft(final OverdraftTransferData data,
                                                                     final GetAccountsInfoForTransactionResponse accountsInfo) {
        return Mono.just(new OverdraftTransferChain())
                .doOnNext(a -> log.info("start overdraft chain"))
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
                                if (has && chain.getPossibleOfTransaction()
                                        .getFxRateId() != null)
                                    return fxRateServiceController
                                            .getById(new FxRateGetByIdRequest(
                                                    chain.getPossibleOfTransaction()
                                                            .getFxRateId()
                                            ))
                                            .doOnNext(a ->
                                                    log.info("has fxRateId before hand " +
                                                            "getting latest conversion by id."));


                                if (has && chain.getPossibleOfTransaction().isMultiFx())
                                    return fxContentQuery
                                            .pinpoint(chain.getPossibleOfTransaction().getId(),
                                                    CurrencyCode.getBaseCurrency(),
                                                    forCurrency)
                                            .doOnNext(a ->
                                                    log.info("pinpointed by base and quote due to having multi fx, {}, {}",
                                                            a.getBaseCurrency(), a.getQuoteCurrency()))
                                            .flatMap(pinpointed -> fxRateServiceController
                                                    .getById(
                                                            new FxRateGetByIdRequest(pinpointed.getFxRateId())
                                                    ))
                                            .doOnNext(a -> log.info("get fx rate by id"))
                                            .switchIfEmpty(defaultLatestConversion(forCurrency)
                                                    .doOnNext(a ->
                                                            log.info("pinpointed not found, fallback " +
                                                                    "to default latest")));


                                return defaultLatestConversion(forCurrency);
                            })
                            .flatMap(chain::latestConversion)
                            .doOnNext(a ->
                                    log.info("required fx rate, put latest conversion " +
                                            "into chain"))
                            .flatMap(overdraftChain ->
                                    internalAccountServiceController.getFxInternalAccounts()
                                            .flatMap(overdraftChain::possibleClearingAccounts)
                            )
                            .doOnNext(a ->
                                    log.info("required fx rate, put clearing internal accounts " +
                                            "into chain"));
                })
                .flatMap(chain -> ledgerAccountQuery
                        .findIdGeneric(data.getLedgerCode().getValue())
                        .flatMap(chain::ledgerAccountId)
                        .doOnNext(a -> log.info("map ledger accounts"))
                )
                .flatMap(chain -> {
                    if (data.hasTransactionLinePinPoint()) {
                        log.info("pinpointing multi fx direction content, {}",
                                data.getPossibleTransactionLineId());
                        return fxDirectionContentQuery
                                .getWithLine(data.getFromAccountId(),
                                        data.getPossibleTransactionLineId())
                                .flatMap(chain::fxDirectionContent)
                                .doOnNext(a ->
                                        log.info("data provided multi fx direction " +
                                                "identity, put direction into chain for multi fx"))
                                .switchIfEmpty(Mono.just(chain)
                                        .doOnNext(a ->
                                                log.info("pinpointed fx direction content not found " +
                                                        "fallback to nothing")));

                    }

                    log.info("does not pinpoint multi fx direction content");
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
                        log.info("fromAccount is not base currency");
                        var fxDirection = FxDirection.TREASURY;


                        if (chain.hasTransaction())
                            fxDirection = chain.getPossibleOfTransaction().getFxDirection();

                        //Handling for system misused
                        if (fxDirection.NONE())
                            fxDirection = FxDirection.TREASURY;


                        log.info("fxDirection using {}", fxDirection);
                        log.info("fxRateData: {}", fxRateData);
                        //Mandatory
                        var latestConversion = chain.getPossibleLatestConversion();

                        if (fxDirection.MULTI() || chain.hasMultiFxDirection()) {
                            log.info("fx direction is multi? {}, has multi fx direction? {}",
                                    fxDirection.MULTI(), chain.hasMultiFxDirection());

                            var directionContent = chain.getPossibleFxDirectionContent();
                            var fromMultiDirection = FxDirection.TREASURY;

                            if (directionContent != null) {
                                fromMultiDirection = directionContent.getFxDirection()
                                        .MULTI()
                                        ? FxDirection.ASK
                                        : directionContent.getFxDirection();
                            }



                            log.info("fromMultiDirection: {}", fromMultiDirection);


                            modifyingAmount = FxRateCurrencyConversion
                                    .V1
                                    .divide(modifyingAmount, latestConversion, fromMultiDirection);

                            fxRateData = replaced(fromMultiDirection, latestConversion);
                        }else {
                            modifyingAmount = FxRateCurrencyConversion
                                    .V1
                                    .divide(modifyingAmount, latestConversion, fxDirection
                                    );
                            fxRateData = replaced(fxDirection, latestConversion);
                        }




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
                            .accountData(fromAccount, originalAmount, originalAmount,
                                    ledgerAccountId, TransactionLineDirection.DEBIT_OVERDRAFT);
                    var collector = AccountData
                            .V1
                            .linearCredit(collectorAccount, modifyingAmount, ledgerAccountId);
                    accountDatas.add(collector);
                    accountDatas.add(fromAccoutData);

                    log.info("final account datas size, {}", accountDatas.size());
                    log.info("original amount: {}", originalAmount);
                    log.info("modifyingAmount: {}", modifyingAmount);


                    var registerData = new PreTransactionRegisterData(
                             TransactionType.OVERDRAFT_PAYMENT,
                             accountDatas, fxRateData
                     ).withTransactionOverdraftContext(toOverdraftContext(data));

                    return registerPipeline.register(registerData);
                });

    }



    private FxRateData replaced(final FxDirection pointing,
                               final FxRateGetResponse latestConversion) {
        return FxRateData.empty(pointing)
                .withId(latestConversion.getFxRateId());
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

            log.info("overdraftTransferData provided overdraftedIds, content size: {}",
                    contents.size());

            return new TransactionOverdraftContext(contents);
        }


        log.info("overdraftTransferData does not provide overdraftedIds, returning nothing");
        return null;
    }


    private Mono<FxRateGetResponse> defaultLatestConversion(final CurrencyCode forCurrency) {
        var request = FxRateGetLatestRequest.withDefault(forCurrency);
        return fxRateServiceController
                .getLatestFxRate(request)
                .doOnNext(a -> log.info("fall back to getting latest conversion"));
    }

}
