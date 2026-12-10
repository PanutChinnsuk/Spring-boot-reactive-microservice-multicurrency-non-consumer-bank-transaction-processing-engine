package com.panut.centralbanking.transactionservice.api.service.fxRate.response;

import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.Objects;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class FxRateMultiGetExplictedResponse {
    private Map<String, FxRateGetResponse> fxRateMap;





    public FxRateGetResponse getFxRate(final CurrencyCode base,
                                       final CurrencyCode quote) {
        var conversion = fxRateMap.get(base.name() + quote.name());

        Objects.requireNonNull(conversion);

        return conversion;
    }
}
