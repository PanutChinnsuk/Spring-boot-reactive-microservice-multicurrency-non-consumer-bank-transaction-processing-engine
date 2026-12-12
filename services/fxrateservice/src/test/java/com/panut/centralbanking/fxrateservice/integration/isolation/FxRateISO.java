package com.panut.centralbanking.fxrateservice.integration.isolation;

import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.fxrateservice.infrastructure.model.FxRate;
import com.panut.centralbanking.fxrateservice.infrastructure.repository.FxRateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class FxRateISO {
    @Autowired
    private FxRateRepository fxRateRepository;



    public FxRate fxRate(CurrencyCode base,
                         CurrencyCode quote,
                         LocalDateTime timestamp) {
        var fxRate = FxRate
                .builder()
                .bidRate(BigDecimal.ONE)
                .askRate(BigDecimal.TEN)
                .treasuryRate(BigDecimal.TEN)
                .baseCurrency(base)
                .quoteCurrency(quote)
                .timestamp(timestamp)
                .build();

        return fxRateRepository.save(fxRate).block();
    }
}
