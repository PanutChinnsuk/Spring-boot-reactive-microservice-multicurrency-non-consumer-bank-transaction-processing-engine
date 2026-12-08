package com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre;

import com.panut.centralbanking.transactionservice.application.transactions.contents.ContentResult;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.chain.TransferMultiGetPipelineChain;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.TransactionMultiCurrencyContext;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.TransactionMultiFxContext;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.TransactionOverdraftContext;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.TransactionReversalContext;
import com.panut.centralbanking.transactionservice.core.TransactionType;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiCurrencyContent;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxContent;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxDirectionContent;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionOverdraftContent;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;


@Slf4j
@Getter
public class PreTransactionRegisterData {
    private final TransactionType transactionType;
    private final Collection<AccountData> accountDatas;
    private final Set<String> usingAccountIds;
    private final FxRateData fxRateData;
    private TransactionReversalContext transactionReversalContext;
    private TransactionMultiFxContext transactionMultiFxContext;
    private TransactionOverdraftContext transactionOverdraftContext;
    private TransactionMultiCurrencyContext transactionMultiCurrencyContext;





    public PreTransactionRegisterData(TransactionType transactionType,
                                      Collection<AccountData> accountDatas,
                                      FxRateData fxRateData) {
        this.transactionType = transactionType;
        this.accountDatas = accountDatas;
        this.usingAccountIds = accountDatas.stream()
                .map(AccountData::getAccountId).collect(Collectors.toSet());

        this.fxRateData = fxRateData;
    }

    public Collection<AccountData> getAccountDatas() {
        return accountDatas;
    }

    public FxRateData getFxRateData() {
        return fxRateData;
    }

    public PreTransactionRegisterData withTransactionReversalContext(
            final TransactionReversalContext transactionReversalContext
    ) {
        this.transactionReversalContext = transactionReversalContext;

        return this;
    }

    public PreTransactionRegisterData withTransactionOverdraftContext(
            final TransactionOverdraftContext transactionOverdraftContext
    ) {
        this.transactionOverdraftContext = transactionOverdraftContext;

        return this;
    }

    public PreTransactionRegisterData withTransactionMultiFxContext(
            final TransactionMultiFxContext transactionMultiFxContext
    ) {
        this.transactionMultiFxContext = transactionMultiFxContext;

        return this;
    }

    public PreTransactionRegisterData withTransactionMultiFxContext(
            final TransferMultiGetPipelineChain chain,
            final Map<String, AccountData> finalizedAccountDatas
            ) {
        var fxRateMultiGetResponse = chain.getFxRateMultiGetResponse();

        if (!chain.hasFxDirection()) {
            log.info("PreTransactionRegisterData does not required auto withTransactionMultiFxContext");
            return this;
        }


        List<TransactionMultiFxContent> contents =
                fxRateMultiGetResponse.getFxRateMap()
                        .values()
                        .stream()
                        .map(fxRate -> TransactionMultiFxContent.builder()
                                .fxRateId(fxRate.getFxRateId())
                                .build()
                                .withBaseCurrency(fxRate.getBaseCurrency())
                                .withQuoteCurrency(fxRate.getQuoteCurrency())

                        ).toList();

        List<TransactionMultiFxDirectionContent> directionContents =
                finalizedAccountDatas
                        .values()
                        .stream()
                        .filter(data -> data.hasPassedTransferDataFxContext())
                                .map(data -> {
                                    var passedFxContext = data
                                            .getPassedTransferDataFxContext();

                                    return TransactionMultiFxDirectionContent
                                            .builder()
                                            .fxDirection(passedFxContext.getDirectionForFx())
                                            .transactionLineId(data.getObjectIdentity())
                                            .build();
                                }).toList();

        log.info("fxRateMultiGetResponse required auto withTransactionMultiFxContext, content size: {}, content direction size: {}",
                directionContents.size(),
                contents.size());

        var context = new TransactionMultiFxContext(contents, directionContents);
        this.transactionMultiFxContext = context;


        return this;
    }

    public PreTransactionRegisterData withTransactionMultiFxContext(
            final TransferMultiGetPipelineChain chain
    ) {
        return withTransactionMultiFxContext(chain, null);
    }

    public PreTransactionRegisterData withTransactionMultiCurrencyContext(
            final TransactionMultiCurrencyContext transactionMultiCurrencyContext
    ) {
        this.transactionMultiCurrencyContext = transactionMultiCurrencyContext;

        return this;
    }


    public PreTransactionRegisterData applyAllContext(final TransactionReversalContext reversalContext,
                                                      final TransactionOverdraftContext overdraftContext,
                                                      final TransactionMultiFxContext multiFxContext,
                                                      final TransactionMultiCurrencyContext multiCurrencyContext) {
        this.transactionReversalContext = reversalContext;
        this.transactionOverdraftContext = overdraftContext;
        this.transactionMultiFxContext = multiFxContext;
        this.transactionMultiCurrencyContext = multiCurrencyContext;


        return this;
    }

    public PreTransactionRegisterData applyWithContentResult(
            final ContentResult contentResult,
            final TransactionReversalContext reversalContext) {
        contentResult.validateVersion();

        var overdraftContext = new TransactionOverdraftContext(
                contentResult.getOverdraftContents()
        );

        var multiFxContext = new TransactionMultiFxContext(
                contentResult.getMultiFxContents(),
                contentResult.getMultiFxDirectionContents().values().stream().toList()
        );

        var multiCurrencyContext = new TransactionMultiCurrencyContext(
                contentResult.getMultiCurrencyContents().values().stream().toList()
        );


        log.info("overdraftContext, has {}, size {}", overdraftContext.hasContents(),
                overdraftContext.getContents().size());
        log.info("multiFxContext, has {}, fxs {}, directions {}", multiFxContext.hasContents(),
                multiFxContext.getContents().size(), multiFxContext.getDirectionContents().size());
        log.info("multiCurrencyContext, has {}, size {}", multiCurrencyContext.hasContents(),
                multiCurrencyContext.getContents().size());


        this.transactionReversalContext = reversalContext;
        this.transactionOverdraftContext = overdraftContext;
        this.transactionMultiFxContext = multiFxContext;
        this.transactionMultiCurrencyContext = multiCurrencyContext;


        return this;
    }
}
