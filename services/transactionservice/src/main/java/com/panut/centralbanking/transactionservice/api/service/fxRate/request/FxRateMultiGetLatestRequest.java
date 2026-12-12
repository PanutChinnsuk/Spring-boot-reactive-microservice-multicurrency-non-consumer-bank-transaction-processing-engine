package com.panut.centralbanking.transactionservice.api.service.fxRate.request;

import jakarta.annotation.Nullable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class FxRateMultiGetLatestRequest {
    private List<CurrencyPairData> currencyPairDataList;

    @Nullable
    private Set<String> withinIds;

    public FxRateMultiGetLatestRequest(final List<CurrencyPairData> currencyPairDataList) {
        this.currencyPairDataList = currencyPairDataList;
    }





    public FxRateMultiGetLatestRequest forcedWithinFxRateIds(final Set<String> withinIds) {
        this.withinIds = withinIds;


        return this;
    }


}
