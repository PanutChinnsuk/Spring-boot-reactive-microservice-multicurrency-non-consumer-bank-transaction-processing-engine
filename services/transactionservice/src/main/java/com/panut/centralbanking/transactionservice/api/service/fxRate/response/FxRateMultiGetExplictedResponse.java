package com.panut.centralbanking.transactionservice.api.service.fxRate.response;

import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.Objects;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Slf4j
public class FxRateMultiGetExplictedResponse {
    private Map<String, FxRateGetResponse> fxRateMap;





    public FxRateGetResponse getFxRate(final CurrencyCode base,
                                       final CurrencyCode quote) {
        var ofBase = base;
        if (base == null)
            ofBase = CurrencyCode.getBaseCurrency();

        log.info("FxRateMultiGetExplictedResponse getFxRate from base {}, to quote {}",
                ofBase, quote);

        var conversion = fxRateMap.get(ofBase.name() + quote.name());

        Objects.requireNonNull(conversion);

        return conversion;
    }
}
