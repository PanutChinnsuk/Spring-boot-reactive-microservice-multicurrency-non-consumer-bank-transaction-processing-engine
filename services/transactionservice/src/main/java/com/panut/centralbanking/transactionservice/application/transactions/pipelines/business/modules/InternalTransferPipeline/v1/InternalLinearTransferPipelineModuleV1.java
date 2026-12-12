package com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.v1;

import com.panut.centralbanking.appcore.exceptions.SystemMisused;
import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.api.service.account.AccountServiceController;
import com.panut.centralbanking.transactionservice.api.service.account.response.GetAccountsInfoForTransactionResponse;
import com.panut.centralbanking.transactionservice.api.service.account.response.queryresult.AccountInfoForTransactionQueryResult;
import com.panut.centralbanking.transactionservice.api.service.fxRate.FxRateServiceController;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.CurrencyPairData;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.FxRateMultiGetLatestRequest;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateGetResponse;
import com.panut.centralbanking.transactionservice.application.calculations.conversions.FxRateCurrencyConversion;
import com.panut.centralbanking.transactionservice.application.calculations.profits.FxRateProfitCalculator;
import com.panut.centralbanking.transactionservice.application.ledgeraccount.query.ExpectedLedgerTypes;
import com.panut.centralbanking.transactionservice.application.ledgeraccount.query.LedgerAccountQuery;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.InternalLinearTransferPipelineData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.policies.ledger.CustomTransferLedgerPolicy;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.policies.ledger.TransferLedgerPolicyEnum;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.chain.TransferMultiGetPipelineChain;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.policies.CustomPerAccountFxTransferDataPolicy;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.v1.data.CustomAccountTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.repository.BusinessPipelineRepository;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.TransactionRegisterPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.AccountData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.FxRateData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.PreTransactionRegisterData;
import com.panut.centralbanking.transactionservice.core.FxDirection;
import com.panut.centralbanking.transactionservice.core.TransactionLineDirection;
import com.panut.centralbanking.transactionservice.core.TransactionType;
import jakarta.annotation.Nullable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.*;


@AllArgsConstructor
@NoArgsConstructor
@Getter
class PerAccountResult {
    private AccountData accountData;
    private BigDecimal accumelatedProfit = BigDecimal.ZERO;
    private BigDecimal accumelatedConverted = BigDecimal.ZERO;

    public PerAccountResult(AccountData accountData) {
        this.accountData = accountData;
    }


    public PerAccountResult accumelateProfit(final BigDecimal amount) {
        this.accumelatedProfit = this.accumelatedProfit.add(amount);

        return this;
    }

    public PerAccountResult accumelateConverted(final BigDecimal amount) {
        this.accumelatedConverted = this.accumelatedConverted.add(amount);

        return this;
    }

    public BigDecimal getAllAccumelated() {
        return this.accumelatedProfit.add(this.accumelatedConverted);
    }
}

@Component
@Slf4j
public class InternalLinearTransferPipelineModuleV1 {
    private final BusinessPipelineRepository repository;
    private final TransactionRegisterPipeline transactionRegisterPipeline;
    private final AccountServiceController accountServiceController;
    private final LedgerAccountQuery ledgerAccountQuery;
    private final FxRateServiceController fxRateServiceController;


    public InternalLinearTransferPipelineModuleV1(BusinessPipelineRepository repository,
                                                  TransactionRegisterPipeline transactionRegisterPipeline,
                                                  AccountServiceController accountServiceController,
                                                  LedgerAccountQuery ledgerAccountQuery,
                                                  FxRateServiceController fxRateServiceController) {
        this.repository = repository;
        this.transactionRegisterPipeline = transactionRegisterPipeline;
        this.accountServiceController = accountServiceController;
        this.ledgerAccountQuery = ledgerAccountQuery;
        this.fxRateServiceController = fxRateServiceController;
    }



    private final TransactionType FIXED_TRANSACTION_TYPE = TransactionType.INTERNAL;



    public Mono<TransactionCreationPipelineResult>
    defaultLinearCustomTransfer(final GetAccountsInfoForTransactionResponse getAccountsInfoForTransactionResponse,
                                final InternalLinearTransferPipelineData pipelineData) {
        return Mono.just(getAccountsInfoForTransactionResponse)
                .doOnNext(a ->
                        log.info("defaultLinearCustomTransfer started with accounts info for transaction " +
                                "response"))
                .flatMap(response -> ledgerAccountQuery
                        .getLedgerAccountMapByCodes(pipelineData.getLedgerCodes(),
                                ExpectedLedgerTypes.ALL())
                        .doOnNext(a -> log.info("Get ledger account map, " +
                                "allowed all type"))
                        .flatMap(ledgerCodeMap ->
                                new TransferMultiGetPipelineChain()
                                        .ledgerCodeMap(ledgerCodeMap))
                        .doOnNext(a -> log.info("Start a transfer (multiGet) data chain " +
                                "and put ledger account map into chain"))
                        .flatMap(chain ->
                                chain.accountsInfoForTransactionResponse(response))
                        .doOnNext(a -> log.info("put accounts info for transaction " +
                                "response into chain"))
                        .flatMap(chain -> {
                            boolean requiredFxRate = response.requiredFxRate() &&
                                    pipelineData.requiredFxRate();
                            log.info("CUSTOM TRANSACTION REQUIRED FX RATE? {}", requiredFxRate);
                            if (requiredFxRate) {
                                List<CurrencyPairData> currencyPairData = new ArrayList<>();

                                pipelineData.getCurrencyPairs().forEach(pair -> {

                                    var baseCurrency= getAccountsInfoForTransactionResponse
                                            .getAccount(pair.getBaseAccountId()).getAccountCurrency();
                                    var quoteQuote = getAccountsInfoForTransactionResponse
                                            .getAccount(pair.getQuoteAccountId()).getAccountCurrency();

                                    currencyPairData.add(new CurrencyPairData(baseCurrency, quoteQuote));

                                });


                                var multiGetRequest = new FxRateMultiGetLatestRequest(currencyPairData);

                                return fxRateServiceController.multiGetLatestFxRateExplicted(
                                                multiGetRequest)
                                        .doOnNext(a ->
                                                log.info("after get fx rate latest conversion"))
                                        .flatMap(latestConversions ->
                                                chain.fxRateMultiGetResponse(latestConversions))
                                        .doOnNext(a -> log.info("put fx rate " +
                                                "latest conversion into chain"));
                            }

                            return Mono.just(chain);
                        })

                )
                .flatMap(chain ->
                        chain.customAccountTransferDataMap(
                        pipelineData
                                .getCustomDatas()
                ))
                .map(chain -> {
                    var response = chain.getGetAccountsInfoForTransactionResponse();
                    var perAccountDatas =
                            chain.getCustomAccountTransferDataMap();



                    Map<String, AccountData> accountDatas = new HashMap<>();
                    List<PerAccountResult> perAccountResults = new ArrayList<>();

                    perAccountDatas.forEach((uniqueKey, data) -> {
                        var account = response.getAccount(data.getAccountId());
                        var perAccountResult = handlePerAccount(data, account,
                                chain);
                        var accountData = perAccountResult.getAccountData();
                        accountData.passContexts(data);



                        String key = getAccountDataIdentifierKey(accountData,
                                data.uniqueIdentityKey());


                        if (accountDatas.containsKey(key)) {
                            log.info("put accountDatas key unique");
                            accountDatas.put(accountData.getObjectIdentity(),
                                    accountData);
                        }else {
                            log.info("put accountDatas key {}", key);
                            accountDatas.put(key, accountData);
                        }





                        perAccountResults.add(perAccountResult);
                    });



                    var transferPolicies = pipelineData.getLedgerPolicies();
                    if (transferPolicies != null) {
                        log.info("Applying account datas and ledger policies");
                        applyingLedgerPolicies(transferPolicies,
                                accountDatas,
                                perAccountResults,
                                chain);

                    }



                    var fxRateData = FxRateData.empty();

                    if (chain.hasFxDirection())
                        fxRateData = FxRateData.empty(FxDirection.MULTI);

                    log.info("final fxRateData direction, [}", fxRateData.getFxDirection());


                    return new PreTransactionRegisterData(FIXED_TRANSACTION_TYPE,
                            accountDatas.values()
                                    .stream()
                                    .toList(),
                            fxRateData)
                            .withTransactionMultiFxContext(chain, accountDatas);
                })
                .doOnNext(a -> log.info("pre register pipeline"))
                .flatMap(transactionRegisterPipeline::register);
    }

    private void applyingLedgerPolicies(final List<CustomTransferLedgerPolicy> transferPolicies,
                                        Map<String, AccountData> modifiableAccountDatas,
                                        final List<PerAccountResult> perAccountResults,
                                        final TransferMultiGetPipelineChain chain) {
        transferPolicies.forEach(policy -> {
            var policyEnum = policy.getPolicyEnum();
            log.info("policy, {}, order, {}", policy, policy.getOrder());

            if (policyEnum.CONTINUE_TRANSACTION()) {
                log.info("is CONTINUE_TRANSACTION");
                var fromAccountKey = policy.getFromAccountKey();
                var targetAccountKey = policy.getTargetAccountKey();

                if (fromAccountKey == null && targetAccountKey == null)
                    throw new SystemMisused("Ledger policy has CONTINUE_TRANSACTION, " +
                            "required fromAccountKey and targetAccountKey, but fromAccountKey " +
                            "is " + fromAccountKey + ", and targetAccountKey is " + targetAccountKey);



                var fromData = modifiableAccountDatas.get(fromAccountKey);
                var targetData = modifiableAccountDatas.get(targetAccountKey);

                if (fromData == null)
                    throw new SystemMisused("Attempt to get from account with key: " + fromAccountKey +
                            " but keys are " + modifiableAccountDatas.keySet());
                if (targetData == null)
                    throw new SystemMisused("Attempt to get target account with key: " + targetAccountKey +
                            " but keys are " + modifiableAccountDatas.keySet());

                BigDecimal toPassOn = fromData.getConvertedAmount();



                var targetAccount = chain.getGetAccountsInfoForTransactionResponse()
                                .getAccount(targetData.getAccountId());
                var mergingWith = chain.getCustomAccountTransferDataMap()
                                .get(targetAccountKey).copyFrom(toPassOn);
                var newResult = handlePerAccount(mergingWith,
                        targetAccount,
                        chain);

                log.info("POLICY APPLIED FOR {}, MERGING: {} with {}",targetAccountKey,
                        targetData.getConvertedAmount(),
                        newResult.getAccountData().getConvertedAmount());
                targetData.merge(newResult.getAccountData());

                log.info("POLICY APPLIED, MERGED RESULT: {}", targetData.getConvertedAmount());

                modifiableAccountDatas.put(targetAccountKey, targetData);
            }

            if (policyEnum.FILL_CLEARING_CREDIT_OR_DEBIT()) {
                log.info("is FILL_CLEARING_CREDIT_OR_DEBIT");
                AccountData modifying = getModifyingClearingAccountData(policy,
                        modifiableAccountDatas, policyEnum);
                log.info("convertedAmount before: {}",
                        modifying.getConvertedAmount());

                perAccountResults.forEach(result -> {
                    modifying.incrementAmount(
                            result.getAllAccumelated());
                });

                log.info("convertedAmount after: {}",
                        modifying.getConvertedAmount());

                modifiableAccountDatas.put(
                        getAccountDataIdentifierKey(modifying,
                                null),
                        modifying
                );

            }
        });
    }

    private String getAccountDataIdentifierKey(final String accountId,
                                               final TransactionLineDirection direction,
                                               final @Nullable String optionalUniqueIdentityKey) {
        if (optionalUniqueIdentityKey != null) {
            log.info("optionalUniqueIdentityKey is not null, return as is");
            return optionalUniqueIdentityKey;
        }


        return accountId + "_" + direction.name();
    }

    private String getAccountDataIdentifierKey(final AccountData accountData,
                                               final @Nullable String optionalUniqueIdentityKey) {
        return getAccountDataIdentifierKey(accountData.getAccountId(),
                accountData.getDirection(),
                optionalUniqueIdentityKey);
    }

    private AccountData getModifyingClearingAccountData(final CustomTransferLedgerPolicy policy,
                                                final Map<String, AccountData> accountDatas,
                                                final TransferLedgerPolicyEnum policyEnum) {
        String preferedAccountId = policy.getStoredAccountId();
        log.info("preferedAccountId, {}", preferedAccountId);

        AccountData clearing = null;

        if (preferedAccountId == null)
            throw new SystemMisused("Custom transfer has policy of " + policyEnum +
                    " that requires an preferedAccountId that leads to account whose purpose " +
                    "is to clear ledger within transaction, but said id is null.");

        TransactionLineDirection direction = null;

        if (policyEnum.FILL_CLEARING_CREDIT())
            direction = TransactionLineDirection.CLEARING_CREDIT;
        if (policyEnum.FILL_CLEARING_DEBIT())
            direction = TransactionLineDirection.CLEARING_DEBIT;

        if (direction == null)
            throw new SystemMisused("Invalid policyEnum to choose direction " +
                    "for getModifyingClearingAccountData");

        String key = getAccountDataIdentifierKey(preferedAccountId,
                direction, null);
        clearing = accountDatas.get(key);

        if (clearing == null)
            throw new IllegalStateException("Account data to modifying key of " + key +
                    " not found. keys: " + accountDatas
                    .keySet().toString());

        return clearing;
    }




    private PerAccountResult handlePerAccount(final CustomAccountTransferData data,
                                              final AccountInfoForTransactionQueryResult account,
                                              final TransferMultiGetPipelineChain chain) {
        BigDecimal baseAmount = data.getBaseAmount();
        CurrencyCode accountCurrency = account.getAccountCurrency();

        String ledgerAccountId = chain.getLedgerCodeMap()
                .get(data.getLedgerCode().getValue());
        TransactionLineDirection direction = data.getDirection();



        if (account.isBaseCurrency()) {
            var latestConversion = chain.getTargetFxRate(data);

            if (data.hasFxContext() && data.hasProfitContext()) {
                log.info("handlePerAccount: account " + account.getId() +
                        " is base currency, but forced profit with fx rate conversion");

                var fxContext = data.getFxContext();
                var profitContext = data.getProfitContext();

                BigDecimal profit = FxRateProfitCalculator
                        .V1.foreignBuyBaseProfit(profitContext.getForeignAmount(),
                                latestConversion,
                                FxRateData.empty(fxContext.getDirectionForFx()));

                log.info("handlePerAccount: account {} profit, {}",account.getId()
                        , profit);

                return new PerAccountResult(AccountData.V1.accountData(account,
                        baseAmount,
                        profit,
                        ledgerAccountId,
                        direction))
                        .accumelateProfit(profit);

            }

            if (data.hasFxContext()) {
                log.info("handlePerAccount: account " + account.getId() +
                        " is base currency, but forced fx rate conversion");

                BigDecimal converted = getConvertedWithFxConversion(data, account,
                        latestConversion);

                return new PerAccountResult(AccountData.V1.accountData(account,
                        baseAmount,
                        converted,
                        ledgerAccountId,
                        direction)).accumelateConverted(converted);

            }

            log.info("handlePerAccount: account {} is base currency, performed 0 fx rate conversion",
                    account.getId());
            log.info("handlePerAccount: account {} is base currency, forced with converted amount? {}",
                    account.getId() ,data.isCustomizedCovertedAmount());

            BigDecimal converted = baseAmount;
            if (data.isCustomizedCovertedAmount()) {
                converted = data.getCustomConvertedAmount();
            }


            var result = new PerAccountResult(AccountData.V1.accountData(account,
                    baseAmount,
                    converted,
                    ledgerAccountId,
                    direction));

            if (baseAmount.compareTo(converted) != 0)
                return result.accumelateConverted(converted);

            return result;
        }



        if (data.isCustomizedCovertedAmount()) {
            log.info("handlePerAccount: account " + account.getId() + " is not base currency, " +
                    "but has converted amount provided from request, performed 0 fx rate conversion");

            return new PerAccountResult(AccountData.V1.accountData(account,
                    baseAmount,
                    data.getCustomConvertedAmount(),
                    ledgerAccountId,
                    direction));
        }


        var latestConversion = chain.getMyFxRate(accountCurrency);

        if (data.convertFromAnotherForeign()) {
            var anotherForeign = chain.getGetAccountsInfoForTransactionResponse()
                    .getAccount(data.getFxContext().getTargetFxAccountCurrencyId());
            var anotherForeignCurrency = anotherForeign.getAccountCurrency();

            log.info("Account is not base currency, but required to use another foreign as " +
                    "base instead of system base currency, " + anotherForeignCurrency +
                    " to " + accountCurrency);

            latestConversion = chain.getMyFxRate(anotherForeign.getAccountCurrency(),
                    accountCurrency);
        }

        if (latestConversion == null) {
            log.info("Latest conversion is null for fx conversion, keys are: {}",
                    chain.getFxRateMultiGetResponse()
                            .getFxRateMap().keySet());
            throw new SystemMisused(
                    "Custom internal transfer data required latest fx rate conversion but is null." +
                            " current account currency: " + accountCurrency);
        }


        log.info("handlePerAccount: account " + account.getId() + " is not base currency, " +
                "performing fx rate conversion");

        BigDecimal convertedAmount = getConvertedWithFxConversion(data, account,
                latestConversion);

        return new PerAccountResult(AccountData.V1.accountData(account,
                baseAmount,
                convertedAmount,
                ledgerAccountId,
                direction));
    }


    private FxRateData toFxRateData(final CurrencyCode quoteCurrency,
                                    final FxDirection fxDirection) {
        return FxRateData.quote(quoteCurrency, fxDirection);
    }

    private BigDecimal decideFxConversion(final CustomPerAccountFxTransferDataPolicy policy,
                                          final BigDecimal baseAmount,
                                          final FxRateData fxRateData,
                                          final FxRateGetResponse latestConversion) {
        if (policy.FOREIGN_PRINCIPAL())
            return baseAmount;

        if (policy.FOREIGN_BUY_BASE())
            return FxRateCurrencyConversion
                    .V1.convertDivide(baseAmount, latestConversion,
                            fxRateData);

        if (policy.BASE_BUY_FOREIGN() || policy.FOREIGN_FROM_FOREIGN())
            return FxRateCurrencyConversion
                    .V1.convertMultiply(baseAmount, latestConversion,
                            fxRateData);





        throw new SystemMisused("Invalid CustomPerAccountFxTransferDataPolicy.");
    }

    private BigDecimal getConvertedWithFxConversion(final CustomAccountTransferData data,
                                                    final AccountInfoForTransactionQueryResult account,
                                                    final FxRateGetResponse latestConversion) {

        var fxContext = data.getFxContext();
        FxDirection directionForFx = data.expectedNotNoneFxDirection()
                .getFxContext().getDirectionForFx();

        FxRateData fxRateData = toFxRateData(account.getAccountCurrency(),
                directionForFx);

        BigDecimal convertedAmount = decideFxConversion(fxContext.getPolicy(),
                data.getBaseAmount(), fxRateData, latestConversion);

        log.info("handlePerAccount: account {} fx direction, {}",account.getId()
                , fxContext.getDirectionForFx());
        log.info("handlePerAccount: account {} converted amount, {}, from base amount, {}, by policy, {}",
                account.getId(), convertedAmount,
                data.getBaseAmount(),
                fxContext.getPolicy()
        );

        return convertedAmount;
    }

}
