package com.panut.centralbanking.fxrateservice.api.data;

import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CurrencyPairData {
    @NotNull
    private CurrencyCode baseCurrency;

    @NotNull
    private CurrencyCode quoteCurrency;
}
