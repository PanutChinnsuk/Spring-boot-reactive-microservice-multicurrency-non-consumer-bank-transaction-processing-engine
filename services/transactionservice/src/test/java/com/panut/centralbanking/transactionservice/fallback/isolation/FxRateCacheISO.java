package com.panut.centralbanking.transactionservice.fallback.isolation;

import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateGetResponse;
import com.panut.centralbanking.transactionservice.application.property.ServiceCachingProperty;
import com.panut.centralbanking.transactionservice.infrastructure.model.cache.FxRateCache;
import com.panut.centralbanking.transactionservice.infrastructure.repository.FxRateCacheRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class FxRateCacheISO {
    @Autowired
    private FxRateCacheRepository repository;

    @Autowired
    private ServiceCachingProperty property;


    public FxRateCache fxRateCache(String id,
                                   LocalDateTime timestamp,
                                   CurrencyCode quote) {
        FxRateGetResponse fxRateGetResponse = new FxRateGetResponse(
                id, BigDecimal.ONE, BigDecimal.TEN,
                BigDecimal.ZERO, BigDecimal.TEN,
                CurrencyCode.getBaseCurrency(),
                quote,
                timestamp
        );


        return repository.save(FxRateCache
                .builder().from(fxRateGetResponse)
                .expiresAt(property.getExpiry())
                .cacheVersion(property.getVersion())
                .build()).block();
    }
}
