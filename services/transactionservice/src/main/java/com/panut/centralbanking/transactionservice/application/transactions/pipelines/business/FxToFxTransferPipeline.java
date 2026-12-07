package com.panut.centralbanking.transactionservice.application.transactions.pipelines.business;

import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.api.service.account.AccountServiceController;
import com.panut.centralbanking.transactionservice.api.service.account.request.GetAccountsInfoForTransactionRequest;
import com.panut.centralbanking.transactionservice.api.service.fxRate.FxRateServiceController;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.FxRateMultiGetLatestRequest;
import com.panut.centralbanking.transactionservice.application.ledgeraccount.query.ExpectedLedgerTypes;
import com.panut.centralbanking.transactionservice.application.ledgeraccount.query.LedgerAccountQuery;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.FxToFxTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.FxToFxTransferPipeline.v1.FxToFxTransferPipelineModuleV1;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.OverdraftTransferPipeline.v1.OverdraftTransferPipelineModuleV1;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.chain.FxToFxPipelineChain;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.repository.BusinessPipelineRepository;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Currency;
import java.util.Set;

@Component
public class FxToFxTransferPipeline {
    private final BusinessPipelineRepository repository;
    private final FxToFxTransferPipelineModuleV1 v1Module;
    private final FxRateServiceController fxRateServiceController;
    private final LedgerAccountQuery ledgerAccountQuery;


    public FxToFxTransferPipeline(BusinessPipelineRepository repository,
                                  FxToFxTransferPipelineModuleV1 v1Module,
                                  FxRateServiceController fxRateServiceController,
                                  LedgerAccountQuery ledgerAccountQuery) {
        this.repository = repository;
        this.v1Module = v1Module;
        this.fxRateServiceController = fxRateServiceController;
        this.ledgerAccountQuery = ledgerAccountQuery;

    }



    public Mono<TransactionCreationPipelineResult> fxToFx(final FxToFxTransferData data) {
        return repository.getAccountsInfoForTransaction(data)
                .map(info -> info.compact()
                        .sort()
                        .expectedQuoteCurrencySize(data.getFixedQuoteCurrencySize())
                        .expectedAllAccountStatusActive()
                        .expectedSize(data.getFixedSize())
                        .expectedInternalSize(data.getInternalSize())
                        .expectedNonInternalSize(data.getNonInternalSize())
                        .expectedAllNonInternalNotBaseCurrency()
                        .expectedBaseCurrencyInternalAccounts()
                )
                .flatMap(info -> {
                    var from = info.getAccount(data.getFromAccountId());
                    var to = info.getAccount(data.getToAccountId());

                    var fromCurrency = from.getAccountCurrency();
                    var toCurrency = to.getAccountCurrency();

                    from.notExpectedAccountCurrency(toCurrency);


                    var chain = new FxToFxPipelineChain();
                    var explictedFxRateRequest =
                            new FxRateMultiGetLatestRequest(
                                    Set.of(fromCurrency, CurrencyCode.getBaseCurrency()),
                                    Set.of(toCurrency, fromCurrency)
                            );

                    return fxRateServiceController.multiGetLatestFxRateExplicted(
                            explictedFxRateRequest)
                            .flatMap(chain::fxRateMultiGetExplictedResponse)
                            .flatMap(fxToFxChain -> fxToFxChain
                                    .accountsInfoForTransactionResponse(info));
                })
                .flatMap(chain -> ledgerAccountQuery
                        .getLedgerAccountMapByCodes(data.getLedgerCodeSet(),
                                ExpectedLedgerTypes.NORMAL_TRANSFER())
                        .flatMap(chain::ledgerCodeMap)
                )
                .flatMap(chain
                        -> v1Module.fxToFxTransfer(chain, data));
    }
}
