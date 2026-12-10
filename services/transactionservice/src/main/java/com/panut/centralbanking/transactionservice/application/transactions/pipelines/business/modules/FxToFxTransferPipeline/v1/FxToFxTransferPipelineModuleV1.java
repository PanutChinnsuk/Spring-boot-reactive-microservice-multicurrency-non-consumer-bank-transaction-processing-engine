package com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.FxToFxTransferPipeline.v1;

import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.api.service.account.response.GetAccountsInfoForTransactionResponse;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateGetResponse;
import com.panut.centralbanking.transactionservice.application.calculations.conversions.FxRateCurrencyConversion;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.FxToFxTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.chain.FxToFxPipelineChain;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.TransactionRegisterPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.TransactionMultiCurrencyContext;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.TransactionMultiFxContext;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.AccountData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.FxRateData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.PreTransactionRegisterData;
import com.panut.centralbanking.transactionservice.core.FxDirection;
import com.panut.centralbanking.transactionservice.core.LedgerType;
import com.panut.centralbanking.transactionservice.core.TransactionType;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiCurrencyContent;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxContent;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxDirectionContent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Slf4j
@Component
public class FxToFxTransferPipelineModuleV1 {
    private final TransactionRegisterPipeline transactionRegisterPipeline;


    public FxToFxTransferPipelineModuleV1(TransactionRegisterPipeline transactionRegisterPipeline) {
        this.transactionRegisterPipeline = transactionRegisterPipeline;

    }


    public final TransactionType FIXED_TRANSACTION_TYPE = TransactionType.FX_TRANSFER;



    public Mono<TransactionCreationPipelineResult> fxToFxTransfer(final FxToFxPipelineChain fxToFxPipelineChain,
                                                                  final FxToFxTransferData data) {
        return Mono.just(fxToFxPipelineChain)
                .map(chain -> {
                    BigDecimal baseAmount = data.getBaseAmount();

                    GetAccountsInfoForTransactionResponse response = chain
                            .getGetAccountsInfoForTransactionResponse();
                    var fromAccount = response.getAccount(data.getFromAccountId());
                    var toAccount = response.getAccount(data.getToAccountId());
                    var internalCollector = response.getAccount(data.getInternalCollectorAccountId());
                    var internalClearing = response.getAccount(data.getInternalClearingAccountId());
                    String ledgerCode = data.getLedgerCode().getValue();
                    String ledgerAccountId = chain.getLedgerCodeMap().get(ledgerCode);

                    var baseForeignCurrency = fromAccount.getAccountCurrency();
                    var targetForeignCurrency = toAccount.getAccountCurrency();
                    var baseCurrency = CurrencyCode.getBaseCurrency();

                    var baseForeignToForeignConversion = chain
                            .getFxRate(baseForeignCurrency, targetForeignCurrency);

                    var baseConversionOfBaseForeign = chain
                            .getFxRate(baseCurrency, baseForeignCurrency);

                    BigDecimal convertedToFinalForeignAmount = FxRateCurrencyConversion
                            .V1.multiply(baseAmount,
                                    baseForeignToForeignConversion,
                                    FxDirection.BID,
                                    targetForeignCurrency);

                    BigDecimal collectingFromBaseForeignAmount = FxRateCurrencyConversion
                            .V1.divide(baseAmount,
                                    baseConversionOfBaseForeign,
                                    FxDirection.ASK);

                    var totalDebitClearing =
                            convertedToFinalForeignAmount
                                    .add(collectingFromBaseForeignAmount);

                    var principal = AccountData.V1.linearDebit(fromAccount,
                            baseAmount,
                            ledgerAccountId);
                    var target = AccountData.V1.fxCredit(toAccount,
                            baseAmount,
                            convertedToFinalForeignAmount,
                            ledgerAccountId);
                    var collector = AccountData.V1.linearCredit(internalCollector,
                            collectingFromBaseForeignAmount,
                            ledgerAccountId);

                    log.info("baseAmount, {}", baseAmount);
                    log.info("convertedToFinalForeignAmount, {}", convertedToFinalForeignAmount);
                    log.info("totalDebitClearing, {}", totalDebitClearing);
                    log.info("collectingFromBaseForeignAmount, {}", collectingFromBaseForeignAmount);

                    List<AccountData> accountDatas = List.of(
                            principal,
                            target,
                            collector,
                            AccountData.V1.linearClearingDebit(internalClearing,
                                    totalDebitClearing,
                                    ledgerAccountId),
                            AccountData.V1.linearClearingCredit(internalClearing,
                                    baseAmount,
                                    ledgerAccountId)
                    );

                    var multiFxContents = List.of(
                            TransactionMultiFxContent
                                    .builder()
                                    .fxRateId(baseForeignToForeignConversion.getFxRateId())
                                    .build()
                                    .withBaseCurrency(baseForeignCurrency)
                                    .withQuoteCurrency(targetForeignCurrency),
                            TransactionMultiFxContent
                                    .builder()
                                    .fxRateId(baseConversionOfBaseForeign.getFxRateId())
                                    .build()
                                    .withBaseCurrency(baseCurrency)
                                    .withQuoteCurrency(baseForeignCurrency),
                            TransactionMultiFxContent
                                    .builder()
                                    .fxRateId(baseConversionOfBaseForeign.getFxRateId())
                                    .build()
                                    .withBaseCurrency(baseCurrency)
                                    .withQuoteCurrency(targetForeignCurrency)
                    );

                    var multiFxDirectionContents = List.of(
                            TransactionMultiFxDirectionContent.builder()
                                    .fxDirection(FxDirection.BID)
                                    .transactionLineId(target.getObjectIdentity())
                                    .build(),
                            TransactionMultiFxDirectionContent.builder()
                                    .fxDirection(FxDirection.MULTI)
                                    .transactionLineId(principal.getObjectIdentity())
                                    .build()
                    );

                    //tracking
                    var multiCurrencyContents = List.of(
                            TransactionMultiCurrencyContent.builder()
                                    .fromCurrency(baseForeignCurrency)
                                    .toCurrency(targetForeignCurrency)
                                    .fromTransactionLineId(principal.getObjectIdentity())
                                    .toTransactionLineId(target.getObjectIdentity())
                                    .build(),
                            TransactionMultiCurrencyContent.builder()
                                    .fromCurrency(baseForeignCurrency)
                                    .toCurrency(baseCurrency)
                                    .fromTransactionLineId(principal.getObjectIdentity())
                                    .toTransactionLineId(collector.getObjectIdentity())
                                    .build()
                    );



                    log.info("multiCurrencyContent size, {}", multiCurrencyContents.size());
                    log.info("multiFxContent size, {}", multiFxContents.size());
                    log.info("multiFxDirectionContent size, {}", multiFxDirectionContents.size());

                    return new PreTransactionRegisterData(FIXED_TRANSACTION_TYPE,
                            accountDatas, FxRateData.empty(FxDirection.MULTI))
                            .withTransactionMultiFxContext(
                                    new TransactionMultiFxContext(multiFxContents,
                                            multiFxDirectionContents))
                            .withTransactionMultiCurrencyContext(
                                    new TransactionMultiCurrencyContext(multiCurrencyContents));
                })
                .doOnNext(a -> log.info("pre register fx to fx transfer pipeline"))
                .flatMap(transactionRegisterPipeline::register);

    }



}
