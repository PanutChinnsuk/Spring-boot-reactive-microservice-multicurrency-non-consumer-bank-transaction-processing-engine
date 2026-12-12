package com.panut.centralbanking.transactionservice.idempotency;



import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.IntegrationDevTest;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateGetResponse;
import com.panut.centralbanking.transactionservice.application.idempotency.IdempotencyService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class IdempotencyTest implements IntegrationDevTest {
    @Autowired
    private IdempotencyService idempotencyService;




    @Test
    public void shouldCycle() {
        var randomObject = new FxRateGetResponse("aa", BigDecimal.ONE,
                BigDecimal.TEN,BigDecimal.ZERO,BigDecimal.TEN,
                CurrencyCode.AED,
                CurrencyCode.THB,
                LocalDateTime.now());

        var key = UUID.randomUUID().toString();

        idempotencyService.setIdempotency(key, randomObject).block();


        var response = idempotencyService
                .checkIdempotency(key, FxRateGetResponse.class).block();

        var object = response.getOptionalBody();

        Assertions.assertNotNull(object);

        Assertions.assertEquals(randomObject.getFxRateId(), object.getFxRateId());
        Assertions.assertEquals(randomObject.getAskRate(), object.getAskRate());
        Assertions.assertEquals(randomObject.getQuoteCurrency(), object.getQuoteCurrency());

    }
}
