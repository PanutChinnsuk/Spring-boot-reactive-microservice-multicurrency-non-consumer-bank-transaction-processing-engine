package com.panut.centralbanking.fxrateservice.api.response;

import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class FxRateMultiGetExplictedResponse {
    private Map<String, FxRateGetResponse> fxRateMap;
}
