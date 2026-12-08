package com.panut.centralbanking.transactionservice.integration.transaction.isolation;

import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.core.FxDirection;
import com.panut.centralbanking.transactionservice.infrastructure.model.Transaction;
import com.panut.centralbanking.transactionservice.infrastructure.model.TransactionLine;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiCurrencyContent;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxContent;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxDirectionContent;
import com.panut.centralbanking.transactionservice.infrastructure.repository.TransactionMultiCurrencyContentRepository;
import com.panut.centralbanking.transactionservice.infrastructure.repository.TransactionMultiFxContentRepository;
import com.panut.centralbanking.transactionservice.infrastructure.repository.TransactionMultiFxDirectionContentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class TransactionMultiFxISO {
    @Autowired
    private TransactionMultiFxContentRepository multiFxRepo;

    @Autowired
    private TransactionMultiFxDirectionContentRepository directionRepo;

    @Autowired
    private TransactionMultiCurrencyContentRepository currencyRepo;


    public TransactionMultiFxContent transactionMultiFxContent(final Transaction transaction,
                                                               final String fxRateId) {
        var content = TransactionMultiFxContent.builder()
                .fxRateId(fxRateId)
                .build()
                .withTransactionId(transaction.getId());

        return multiFxRepo.save(content).block();
    }

    public TransactionMultiFxContent transactionMultiFxContent(final Transaction transaction,
                                                               final String fxRateId,
                                                               final CurrencyCode base,
                                                               final CurrencyCode quote) {
        var content = TransactionMultiFxContent.builder()
                .fxRateId(fxRateId)
                .build()
                .withTransactionId(transaction.getId())
                .withBaseCurrency(base)
                .withQuoteCurrency(quote);

        return multiFxRepo.save(content).block();
    }



    public TransactionMultiFxDirectionContent transactionMultiFxDirectionContent(final Transaction transaction,
                                                                        final TransactionLine line,
                                                                        final FxDirection fxDirection) {
        var content = TransactionMultiFxDirectionContent.builder()
                .fxDirection(fxDirection)
                .transactionLineId(line.getId())
                .build()
                .withTransactionId(transaction.getId());

        return directionRepo.save(content).block();
    }


    public TransactionMultiCurrencyContent transactionMultiCurrencyContent(
            final Transaction transaction,
            final TransactionLine from,
            final TransactionLine to,
            final CurrencyCode base,
            final CurrencyCode quote
    ) {
        var currency = TransactionMultiCurrencyContent.builder()
                .fromTransactionLineId(from.getId())
                .toTransactionLineId(to.getId())
                .fromCurrency(base)
                .toCurrency(quote)
                .build()
                .withTransactionId(transaction.getId());


        return currencyRepo.save(currency).block();
    }

}
