package com.panut.centralbanking.transactionservice.api.service.fxRate.request;

import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CurrencyPairData {
    private CurrencyCode baseCurrency;
    private CurrencyCode quoteCurrency;
}
