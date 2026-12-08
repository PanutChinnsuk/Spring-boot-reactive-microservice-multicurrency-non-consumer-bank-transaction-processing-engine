package com.panut.centralbanking.transactionservice.integration.transaction.isolation.orchest;

import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.core.FxDirection;
import com.panut.centralbanking.transactionservice.core.TransactionLineDirection;
import com.panut.centralbanking.transactionservice.core.TransactionStatus;
import com.panut.centralbanking.transactionservice.core.TransactionType;
import com.panut.centralbanking.transactionservice.infrastructure.model.Transaction;
import com.panut.centralbanking.transactionservice.integration.transaction.isolation.OverdraftContentISO;
import com.panut.centralbanking.transactionservice.integration.transaction.isolation.TransactionISO;
import com.panut.centralbanking.transactionservice.integration.transaction.isolation.TransactionMultiFxISO;
import com.panut.centralbanking.transactionservice.testrepository.TransactionLineTestRepository;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class TransactionCopyPipelineISO {
    @Autowired
    private TransactionISO transactionISO;

    @Autowired
    private OverdraftContentISO overdraftContentISO;

    @Autowired
    private TransactionMultiFxISO multiFxISO;

    @Autowired
    private TransactionLineTestRepository lineTestRepository;

    private String account1 = SeededDatabase.ID_NORMAL_ACCOUNT_1;
    private String account2 = SeededDatabase.ID_NORMAL_ACCOUNT_2;
    private String ledgerAccount1 = SeededDatabase.ID_LEDGER_ACCOUNT_ASSET;
    private String fxRate1 = SeededDatabase.ID_FX_RATE_USD_THB;
    private String fxRate2 = SeededDatabase.ID_FX_RATE_USD_AED;
    private String fxRate3 = SeededDatabase.ID_FX_RATE_USD_CAD;
    private String reversedOfTx1 = SeededDatabase.ID_TRANSACTION_ASSET_EXPENSE;
    private String overdraft1 = SeededDatabase.ID_EMPTY_ACCOUNT_OVERDRAFT_1;
    private String overdraft2 = SeededDatabase.ID_EMPTY_ACCOUNT_OVERDRAFT_2;


    private Transaction defaultCase() {
        var tx = transactionISO.transaction(TransactionType.ASSET_EXPENSE,
                TransactionStatus.CANCELLED);
        var line1 = transactionISO.transactionLine(tx, account1,
                BigDecimal.ONE, BigDecimal.ONE,
                TransactionLineDirection.CREDIT,
                ledgerAccount1);
        var line2 = transactionISO.transactionLine(tx, account2,
                BigDecimal.ONE, BigDecimal.ONE,
                TransactionLineDirection.DEBIT,
                ledgerAccount1);



        return tx;
    }


    public Transaction commonCaseWithReversed() {
        var tx = defaultCase();
        var profile = transactionISO
                .transactionProfile(tx, FxDirection.MULTI, fxRate1,
                        reversedOfTx1);
        return tx;
    }

    public Transaction commonCaseWithNoReversed() {
        var tx = defaultCase();
        var profile = transactionISO
                .transactionProfile(tx, FxDirection.MULTI, fxRate1,
                        null);
        return tx;
    }

    public Transaction commonCase() {
        var tx = defaultCase();
        var profile = transactionISO
                .transactionProfile(tx, FxDirection.MULTI, null,
                        null);
        return tx;
    }

    public Transaction worstCase() {
        var tx = commonCase();

        var lines = lineTestRepository.findByTransactionId(tx.getId()).collectList()
                        .block();

        overdraftContentISO.transactionOverdraftContent(tx, overdraft1);
        overdraftContentISO.transactionOverdraftContent(tx, overdraft2);

        multiFxISO.transactionMultiFxContent(tx, fxRate1);
        multiFxISO.transactionMultiFxContent(tx, fxRate2);
        multiFxISO.transactionMultiFxContent(tx, fxRate3);

        Assertions.assertTrue(!lines.isEmpty());
        Assertions.assertEquals(2, lines.size());
        lines.forEach(line -> {
            multiFxISO.transactionMultiFxDirectionContent(tx, line,
                    FxDirection.BID);
        });

        multiFxISO.transactionMultiCurrencyContent(tx,
                lines.getFirst(),
                lines.getLast(),
                CurrencyCode.CAD,
                CurrencyCode.AED);

        multiFxISO.transactionMultiCurrencyContent(tx,
                lines.getFirst(),
                lines.getLast(),
                CurrencyCode.USD,
                CurrencyCode.CAD);



        return tx;
    }
}
