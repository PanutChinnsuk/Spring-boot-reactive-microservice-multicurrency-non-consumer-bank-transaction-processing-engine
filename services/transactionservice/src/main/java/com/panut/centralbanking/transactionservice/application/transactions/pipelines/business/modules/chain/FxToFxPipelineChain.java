package com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.chain;

import com.panut.centralbanking.appcore.exceptions.CriticalFailureException;
import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.api.service.account.response.GetAccountsInfoForTransactionResponse;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateGetResponse;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateMultiGetExplictedResponse;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.FxRateData;
import lombok.Getter;
import reactor.core.publisher.Mono;

import java.util.Map;

@Getter
public class FxToFxPipelineChain {
    private FxRateMultiGetExplictedResponse fxRateMultiGetExplictedResponse;
    private Map<String, String> ledgerCodeMap;
    private GetAccountsInfoForTransactionResponse getAccountsInfoForTransactionResponse;




    public Mono<FxToFxPipelineChain> fxRateMultiGetExplictedResponse(
            final FxRateMultiGetExplictedResponse fxRateMultiGetExplictedResponse) {
        return Mono.defer(() -> {
            this.fxRateMultiGetExplictedResponse = fxRateMultiGetExplictedResponse;

            return Mono.just(this);
        });
    }


    public Mono<FxToFxPipelineChain> ledgerCodeMap(final Map<String, String> ledgerCodeMap) {
        return Mono.defer(() -> {
            this.ledgerCodeMap = ledgerCodeMap;

            return Mono.just(this);
        });
    }



    public Mono<FxToFxPipelineChain> accountsInfoForTransactionResponse
            (final GetAccountsInfoForTransactionResponse getAccountsInfoForTransactionResponse) {
        return Mono.defer(() -> {
            this.getAccountsInfoForTransactionResponse = getAccountsInfoForTransactionResponse;

            return Mono.just(this);
        });
    }


    public FxRateGetResponse getFxRate(final CurrencyCode base,
                                       final CurrencyCode quote) {
        var latestConversion = fxRateMultiGetExplictedResponse
                .getFxRateMap()
                .get(base.name() + quote.name());

        if (latestConversion == null)
            throw new CriticalFailureException("Transfer required base of " +
                    base + " and quote of " + quote + " but not found.");

        return latestConversion;
    }


}
