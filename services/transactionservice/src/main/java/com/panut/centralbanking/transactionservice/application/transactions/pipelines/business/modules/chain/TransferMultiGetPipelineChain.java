package com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.chain;

import com.panut.centralbanking.appcore.exceptions.SystemMisused;
import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.api.service.account.response.GetAccountsInfoForTransactionResponse;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateGetResponse;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateMultiGetExplictedResponse;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateMultiGetResponse;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.v1.data.CustomAccountTransferData;
import jakarta.annotation.Nullable;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Getter
public class TransferMultiGetPipelineChain {
    private FxRateMultiGetExplictedResponse fxRateMultiGetResponse;
    private Map<String, String> ledgerCodeMap;
    private GetAccountsInfoForTransactionResponse getAccountsInfoForTransactionResponse;
    private Map<String, CustomAccountTransferData> customAccountTransferDataMap;
    private AtomicInteger globalCounter = new AtomicInteger(0);

    private FxRateGetResponse possibleSingleFxRate;


    public FxRateGetResponse getTargetFxRate(final CustomAccountTransferData data) {
        if (possibleSingleFxRate != null) {
            log.info("possibleSingleFxRate found due to single size fx rate map");
            return possibleSingleFxRate;
        }

        String ofAccountId = null;


        if (data.hasFxContext()) {
            ofAccountId = data.getFxContext().getTargetFxAccountCurrencyId();
            log.info("data hasFxContext, ofAccountId value: {}", ofAccountId);
        }


        if (ofAccountId == null && possibleSingleFxRate == null) {
            log.info("ofAccountId and possibleSingleFxRate are null");
            return null;
        }





        var account = getAccountsInfoForTransactionResponse
                .getAccount(ofAccountId);
        var accountCurrency = account.getAccountCurrency();


        return getMyFxRate(accountCurrency);
    }

    public FxRateGetResponse getMyFxRate(
            final @Nullable CurrencyCode base,
            final CurrencyCode accountCurrency) {


        var fxRate = fxRateMultiGetResponse.getFxRate(base, accountCurrency);



        return fxRate;
    }

    public FxRateGetResponse getMyFxRate(final CurrencyCode accountCurrency) {
        return getMyFxRate(null, accountCurrency);
    }

    public boolean hasFxDirection() {
        return fxRateMultiGetResponse != null
                && fxRateMultiGetResponse.getFxRateMap() != null
                && !fxRateMultiGetResponse.getFxRateMap().isEmpty();
    }


    public Mono<TransferMultiGetPipelineChain> fxRateMultiGetResponse(final FxRateMultiGetExplictedResponse fxRateMultiGetResponse) {
        return Mono.defer(() -> {
            Objects.requireNonNull(fxRateMultiGetResponse.getFxRateMap());

            if (getAccountsInfoForTransactionResponse == null)
                return Mono.error(
                        () -> new SystemMisused(
                                "getAccountsInfoForTransactionResponse required before fxRateMultiGetResponse"
                        )
                );

            this.fxRateMultiGetResponse = fxRateMultiGetResponse;

            var map = fxRateMultiGetResponse.getFxRateMap();
            log.info("fxRateMulti map size: {}, quotes: {}", map.size(),
                    map.keySet());

            if (map.size() == 1) {
                possibleSingleFxRate = map
                        .values().stream().findFirst().get();

                log.info("mutilGet fx rate response size is 1, mapping possibleSingleFxRate, null? {}",
                        possibleSingleFxRate == null);
            }

            return Mono.just(this);
        });
    }

    public Mono<TransferMultiGetPipelineChain> ledgerCodeMap(final Map<String, String> ledgerCodeMap) {
        return Mono.defer(() -> {
            this.ledgerCodeMap = ledgerCodeMap;

            return Mono.just(this);
        });
    }



    public Mono<TransferMultiGetPipelineChain> accountsInfoForTransactionResponse
            (final GetAccountsInfoForTransactionResponse getAccountsInfoForTransactionResponse) {
        return Mono.defer(() -> {
            this.getAccountsInfoForTransactionResponse = getAccountsInfoForTransactionResponse;

            return Mono.just(this);
        });
    }

    public Mono<TransferMultiGetPipelineChain> customAccountTransferDataMap
            (final List<CustomAccountTransferData> customAccountTransferData) {
        return Mono.defer(() -> {
            this.customAccountTransferDataMap = customAccountTransferData
                    .stream()
                    .collect(Collectors.toMap(
                            data -> {
                                String optionalUniqueIndentityKey = data
                                        .getOptionalUniqueIdentityKey();

                                if (optionalUniqueIndentityKey != null) {
                                    log.info("customAccountTransferDataMap set key as " +
                                            optionalUniqueIndentityKey);
                                    return optionalUniqueIndentityKey;
                                }

                                
                                return data.getAccountId() +
                                        globalCounter.incrementAndGet();
                            },
                            Function.identity()
                    ));

            return Mono.just(this);
        });
    }
}
