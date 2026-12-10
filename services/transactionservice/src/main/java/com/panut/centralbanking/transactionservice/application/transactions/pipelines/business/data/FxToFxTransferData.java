package com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data;

import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.appcore.exceptions.SystemMisused;
import com.panut.centralbanking.appcore.util.ListValues;
import com.panut.centralbanking.transactionservice.application.ledgeraccount.LedgerCode;
import lombok.Data;
import lombok.Getter;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;


@Getter
@Data
public class FxToFxTransferData extends BaseBuyForeignTransferData{
    private final int fixedQuoteCurrencySize = 2;

    public FxToFxTransferData(String fromAccountId,
                                      String toAccountId,
                                      BigDecimal baseAmount) {
        super(fromAccountId, toAccountId, baseAmount);
    }

    public FxToFxTransferData withCollectorAccountId(final String collectorAccountId) {
        withInternalCollectorAccountId(collectorAccountId);

        return this;
    }

    public FxToFxTransferData withClearingAccountId(final String clearingAccountId) {
        withInternalClearingAccountId(clearingAccountId);

        return this;
    }


}

