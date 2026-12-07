package com.panut.centralbanking.transactionservice.api.service.fxRate.response;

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
