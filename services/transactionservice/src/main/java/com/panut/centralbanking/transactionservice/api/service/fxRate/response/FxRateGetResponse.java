package com.panut.centralbanking.transactionservice.api.service.fxRate.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.appcore.exceptions.SystemMisused;
import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.core.FxDirection;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class FxRateGetResponse {
    private String fxRateId;
    private BigDecimal bidRate;
    private BigDecimal askRate;
    private BigDecimal midRate;
    private BigDecimal treasuryRate;
    private CurrencyCode baseCurrency;
    private CurrencyCode quoteCurrency;



    @JsonIgnore
    public BigDecimal getRate(final FxDirection fxDirection) {
        return switch (fxDirection) {
            case ASK -> this.askRate;
            case BID -> this.bidRate;
            case MID -> this.midRate;
            case TREASURY -> this.treasuryRate;
            case NONE -> BigDecimal.ONE;
            case MULTI -> throw new SystemMisused("FxDirection " + fxDirection +
                    " is used to define a transaction that contain multiple fx rates only, " +
                    "which does not relies on a single fxRate data.");
        };
    }

    @JsonIgnore
    public void expectedQuoteCurrency(final CurrencyCode quoteCurrency) {
        if (!this.quoteCurrency.equals(quoteCurrency))
            throw new BusinessException("Expecting latest conversion quote currency for " +
                    quoteCurrency + " but current quote is " + this.quoteCurrency);
    }

    @JsonIgnore
    public void expectedBaseCurrency(final CurrencyCode baseCurrency) {
        if (!this.baseCurrency.equals(baseCurrency))
            throw new BusinessException("Expecting latest conversion base currency for " +
                    baseCurrency + " but current base is " + this.baseCurrency);
    }




}
