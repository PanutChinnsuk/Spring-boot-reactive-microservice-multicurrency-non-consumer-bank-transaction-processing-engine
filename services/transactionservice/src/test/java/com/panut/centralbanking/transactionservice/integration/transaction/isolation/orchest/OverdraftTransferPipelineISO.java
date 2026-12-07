package com.panut.centralbanking.transactionservice.integration.transaction.isolation.orchest;

import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.core.FxDirection;
import com.panut.centralbanking.transactionservice.core.TransactionLineDirection;
import com.panut.centralbanking.transactionservice.infrastructure.model.Transaction;
import com.panut.centralbanking.transactionservice.infrastructure.model.TransactionLine;
import com.panut.centralbanking.transactionservice.infrastructure.model.TransactionProfile;
import com.panut.centralbanking.transactionservice.infrastructure.model.datacontent.TransactionMultiFxDirectionContent;
import com.panut.centralbanking.transactionservice.integration.transaction.isolation.OverdraftContentISO;
import com.panut.centralbanking.transactionservice.integration.transaction.isolation.TransactionISO;
import com.panut.centralbanking.transactionservice.integration.transaction.isolation.TransactionMultiFxISO;
import com.panut.centralbanking.transactionservice.integration.transaction.isolation.orchest.values.OverdraftTransferPipelineValues;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class OverdraftTransferPipelineISO {
    @Autowired
    private TransactionISO transactionISO;

    @Autowired
    private OverdraftContentISO overdraftContentISO;

    @Autowired
    private TransactionMultiFxISO multiFxISO;

    private String fxRateId1 = SeededDatabase.ID_FX_RATE_USD_THB;
    private String fxRateId2 = SeededDatabase.ID_FX_RATE_USD_AED;
    private String ledgerAccount1 = SeededDatabase.ID_LEDGER_ACCOUNT_ASSET;

    public TransactionProfile caseTxWithFxRateId() {
        var tx = transactionISO.transaction();
        var tp = transactionISO.transactionProfile(tx, FxDirection.BID, fxRateId1,
                null);

        return tp;
    }

    public TransactionProfile caseTxWithNoFxRateId() {
        var tx = transactionISO.transaction();
        var tp = transactionISO.transactionProfile(tx, FxDirection.ASK, null,
                null);

        return tp;
    }




    public TransactionMultiFxDirectionContent caseTxWithMultiDirection(String payingAccount,
                                                              FxDirection fxDirection) {
        var tx = transactionISO.transaction();
        var tp = transactionISO.transactionProfile(tx, FxDirection.MULTI, null,
                null);
        var line = transactionISO.transactionLine(tx, payingAccount,
                BigDecimal.ONE, BigDecimal.ONE,
                TransactionLineDirection.DEBIT,
                ledgerAccount1);

        var direction = multiFxISO.transactionMultiFxDirectionContent(tx, line,
                fxDirection);

        return direction;
    }

    public OverdraftTransferPipelineValues caseTxWithMultiFxAndMultiDirection(
            String payingAccount,
            FxDirection fxDirection,
            CurrencyCode quoteCurrency) {
        var tx = transactionISO.transaction();
        var tp = transactionISO.transactionProfile(tx, FxDirection.MULTI, null,
                null);
        var line = transactionISO.transactionLine(tx, payingAccount,
                BigDecimal.ONE, BigDecimal.ONE,
                TransactionLineDirection.DEBIT,
                ledgerAccount1);

        var direction = multiFxISO.transactionMultiFxDirectionContent(tx, line,
                fxDirection);

        var fx1 = multiFxISO
                .transactionMultiFxContent(tx, fxRateId1,
                        CurrencyCode.getBaseCurrency(),
                        quoteCurrency == null
                                ? CurrencyCode.AED
                                : quoteCurrency);
        var fx2 = multiFxISO
                .transactionMultiFxContent(tx, fxRateId2,
                        CurrencyCode.getBaseCurrency(),
                        CurrencyCode.CAD);

        return new OverdraftTransferPipelineValues(direction, fx1);
    }


}
