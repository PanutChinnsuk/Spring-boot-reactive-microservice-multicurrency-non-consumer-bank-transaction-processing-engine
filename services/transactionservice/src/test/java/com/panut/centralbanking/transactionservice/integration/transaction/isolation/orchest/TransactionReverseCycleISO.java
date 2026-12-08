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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class TransactionReverseCycleISO {
    @Autowired
    private TransactionISO transactionISO;

    @Autowired
    private OverdraftContentISO overdraftContentISO;

    @Autowired
    private TransactionMultiFxISO multiFxISO;


    private String account1 = SeededDatabase.ID_NORMAL_ACCOUNT_1;
    private String account2 = SeededDatabase.ID_NORMAL_ACCOUNT_2;
    private String internal1 = SeededDatabase.ID_INTERNAL_ACCOUNT_1;
    private String internal2 = SeededDatabase.ID_INTERNAL_ACCOUNT_2;
    private String ledgerAccount1 = SeededDatabase.ID_LEDGER_ACCOUNT_NO_ASSET_EXPENSE;
    private String fxRateId = SeededDatabase.ID_FX_RATE_USD_AED;
    private String overdraftId = SeededDatabase.ID_EMPTY_ACCOUNT_OVERDRAFT_1;


    private Transaction defaultCase(String fxRateId,
                                    FxDirection fxDirection) {
        var tx = transactionISO.transaction(TransactionType.TRANSFER,
                TransactionStatus.POSTED);
        var pf = transactionISO.transactionProfile(tx,
                fxDirection, fxRateId, null);

        var line1 = transactionISO
                .transactionLine(tx, account1, BigDecimal.ONE, BigDecimal.ONE,
                        TransactionLineDirection.DEBIT, ledgerAccount1);
        var line2 = transactionISO
                .transactionLine(tx, account1, BigDecimal.ONE, BigDecimal.ONE,
                        TransactionLineDirection.DEBIT, ledgerAccount1);
        var line3 = transactionISO
                .transactionLine(tx, account2, BigDecimal.TWO, BigDecimal.TWO,
                        TransactionLineDirection.CREDIT, ledgerAccount1);
        var line4 = transactionISO
                .transactionLine(tx, internal1, BigDecimal.valueOf(5),
                        BigDecimal.valueOf(5),
                        TransactionLineDirection.CLEARING_CREDIT, ledgerAccount1);
        var line5 = transactionISO
                .transactionLine(tx, internal2, BigDecimal.valueOf(5),
                        BigDecimal.valueOf(5),
                        TransactionLineDirection.CLEARING_DEBIT, ledgerAccount1);

        return tx;
    }

    public Transaction caseSettled() {
        var tx = defaultCase(null, FxDirection.BID);

        return tx;
    }

    public Transaction caseSettledWithFxRateId() {
        var tx = defaultCase(fxRateId, FxDirection.NONE);

        return tx;
    }

    public Transaction worstCase() {
        var tx = defaultCase(fxRateId, FxDirection.MULTI);

        var line1 = transactionISO
                .transactionLine(tx, account1, BigDecimal.ONE, BigDecimal.ONE,
                        TransactionLineDirection.DEBIT, ledgerAccount1);
        var line2 = transactionISO
                .transactionLine(tx, account2, BigDecimal.ONE, BigDecimal.ONE,
                        TransactionLineDirection.CREDIT, ledgerAccount1);

        var line3 = transactionISO
                .transactionLine(tx, account1, BigDecimal.TEN, BigDecimal.TEN,
                        TransactionLineDirection.DEBIT_OVERDRAFT, ledgerAccount1);
        var line4 = transactionISO
                .transactionLine(tx, account2, BigDecimal.TEN, BigDecimal.TEN,
                        TransactionLineDirection.CREDIT_OVERDRAFT, ledgerAccount1);

        var line5 = transactionISO
                .transactionLine(tx, internal2, BigDecimal.TEN, BigDecimal.TEN,
                        TransactionLineDirection.CLEARING_DEBIT, ledgerAccount1);
        var line6 = transactionISO
                .transactionLine(tx, internal1, BigDecimal.valueOf(9), BigDecimal.valueOf(9),
                        TransactionLineDirection.CLEARING_CREDIT, ledgerAccount1);
        var line7 = transactionISO
                .transactionLine(tx, internal1, BigDecimal.ONE, BigDecimal.ONE,
                        TransactionLineDirection.CLEARING_CREDIT, ledgerAccount1);

        overdraftContentISO.transactionOverdraftContent(tx, overdraftId);
        overdraftContentISO.transactionOverdraftContent(tx, overdraftId);

        multiFxISO.transactionMultiFxContent(tx, fxRateId);
        multiFxISO.transactionMultiFxContent(tx, fxRateId);

        multiFxISO.transactionMultiFxDirectionContent(tx, line1, FxDirection.BID);
        multiFxISO.transactionMultiFxDirectionContent(tx, line2, FxDirection.MID);

        multiFxISO.transactionMultiCurrencyContent(tx, line1, line2,
                CurrencyCode.CAD, CurrencyCode.AED);
        multiFxISO.transactionMultiCurrencyContent(tx, line1, line2,
                CurrencyCode.USD, CurrencyCode.CAD);

        return tx;
    }
}
