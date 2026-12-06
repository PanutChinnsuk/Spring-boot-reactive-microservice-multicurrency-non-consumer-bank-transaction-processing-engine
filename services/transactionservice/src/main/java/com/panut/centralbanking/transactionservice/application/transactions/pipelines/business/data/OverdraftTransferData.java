package com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data;

import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.appcore.exceptions.SystemMisused;
import com.panut.centralbanking.appcore.util.ListValues;
import com.panut.centralbanking.transactionservice.application.ledgeraccount.LedgerCode;
import lombok.Data;
import lombok.Getter;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.*;


@Getter
@Data
public class OverdraftTransferData implements AbstractPipelineTransferData{
    private final String fromAccountId;
    private final String collectorAccountId;
    private final BigDecimal amount;
    private final int fixedNonInternalSize = 1;
    private final int fixedInternalSize = 1;
    private final int fixedSize = fixedNonInternalSize + fixedInternalSize;

    private LedgerCode ledgerCode;
    private Set<String> accountIdSet = new HashSet<>();

    private List<String> possibleOfOverdraftedIds;
    private String possibleOfTransactionId;
    private String possibleTransactionLineId;

    public OverdraftTransferData(String fromAccountId,
                                 String collectorAccountId,
                                 BigDecimal amount) {
        this.fromAccountId = fromAccountId;
        this.collectorAccountId = collectorAccountId;
        this.amount = amount;
    }

    public OverdraftTransferData withLedgerCode(final LedgerCode ledgerCode) {
        this.ledgerCode = ledgerCode;
        return this;
    }

    public OverdraftTransferData withOfOverdraftedIds(
            final List<String> ofOverdraftedIds) {
        if (!ListValues.hasValue(possibleOfOverdraftedIds))
            throw new SystemMisused("ofOverdraftedIds for OverdraftTransferData " +
                    "can only be set once.");

        this.possibleOfOverdraftedIds = ofOverdraftedIds;
        return this;
    }



    public OverdraftTransferData withOfTransactionId(
            final String transactionId,
            final String transactionLineId) {
        if (transactionId != null && transactionLineId != null)
            throw new SystemMisused("ofTransaction id and ofTransactionLineId for OverdraftTransferData " +
                    "can only be set once.");

        this.possibleOfTransactionId = transactionId;
        this.possibleTransactionLineId = transactionLineId;
        return this;
    }





    @Override
    public Mono<Void> validate() {
        return Mono.defer(() -> {
            Objects.requireNonNull(fromAccountId);
            Objects.requireNonNull(collectorAccountId);
            Objects.requireNonNull(ledgerCode);
            return Mono.empty();
        });
    }

    @Override
    public Set<String> getLedgerCodeSet() {
        return Set.of(ledgerCode.getValue());
    }

    @Override
    public Set<String> asAccountIds() {
        this.accountIdSet.add(this.fromAccountId);
        this.accountIdSet.add(this.collectorAccountId);

        return this.accountIdSet;
    }

    public boolean hasOfOverdraftedIds() {
        return ListValues.hasValue(possibleOfOverdraftedIds);
    }

    public boolean hasOfTransactionId() {
        return this.possibleOfTransactionId != null;
    }


    public boolean hasTransactionLinePinPoint() {
        return this.possibleTransactionLineId != null;
    }





}

