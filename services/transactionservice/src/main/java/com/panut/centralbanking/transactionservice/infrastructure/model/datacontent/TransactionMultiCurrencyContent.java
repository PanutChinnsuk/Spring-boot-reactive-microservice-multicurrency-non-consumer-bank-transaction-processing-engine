package com.panut.centralbanking.transactionservice.infrastructure.model.datacontent;

import com.panut.centralbanking.appR2dbccore.persistence.UUIDBasedStringEntity;
import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("transaction_multi_currency_contents")
@NoArgsConstructor
@Getter
public class TransactionMultiCurrencyContent extends UUIDBasedStringEntity {
    @Column("transaction_id")
    private String transactionId;

    @Column("from_transaction_line_id")
    private String fromTransactionLineId;

    @Column("to_transaction_line_id")
    private String toTransactionLineId;

    @Column("from_currency")
    private CurrencyCode fromCurrency;

    @Column("to_currency")
    private CurrencyCode toCurrency;

    @Builder
    public TransactionMultiCurrencyContent(String fromTransactionLineId,
                                           String toTransactionLineId,
                                           CurrencyCode fromCurrency,
                                           CurrencyCode toCurrency) {
        this.fromTransactionLineId = fromTransactionLineId;
        this.toTransactionLineId = toTransactionLineId;
        this.fromCurrency = fromCurrency;
        this.toCurrency = toCurrency;

        setInsert();
    }


    public TransactionMultiCurrencyContent withTransactionId(final String transactionId) {
        this.transactionId = transactionId;

        return this;
    }

    public TransactionMultiCurrencyContent newDestination(final String fromTransactionLine,
                                                          final String toTransationLine) {
        this.fromTransactionLineId = fromTransactionLine;
        this.toTransactionLineId = toTransationLine;

        return this;
    }
}
