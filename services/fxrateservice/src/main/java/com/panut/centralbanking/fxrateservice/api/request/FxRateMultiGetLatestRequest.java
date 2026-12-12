package com.panut.centralbanking.fxrateservice.api.request;

import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.fxrateservice.api.data.CurrencyPairData;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class FxRateMultiGetLatestRequest {
    @NotNull
    @NotEmpty
    private List<@Valid CurrencyPairData> currencyPairDataList;

    @Nullable
    private Set<String> withinIds;


    public FxRateMultiGetLatestRequest(List<@Valid CurrencyPairData> currencyPairDataList) {
        this.currencyPairDataList = currencyPairDataList;
    }
}
