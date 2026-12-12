package com.panut.centralbanking.transactionservice.fallback;

import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.IntegrationDevTest;
import com.panut.centralbanking.transactionservice.api.service.fxRate.FxRateServiceController;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.FxRateGetByIdRequest;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.FxRateGetLatestRequest;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.FxRateMultiGetLatestRequest;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.CurrencyPairData;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateGetResponse;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateMultiGetExplictedResponse;
import com.panut.centralbanking.transactionservice.application.caching.FxRateServiceFallbackService;
import com.panut.centralbanking.transactionservice.application.property.ServiceCachingProperty;
import com.panut.centralbanking.transactionservice.fallback.isolation.FxRateCacheISO;
import com.panut.centralbanking.transactionservice.infrastructure.repository.FxRateCacheRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class FxRateServiceFallbackTest implements IntegrationDevTest {
    @MockitoSpyBean
    private FxRateServiceController fxRateServiceController;

    @Autowired
    private FxRateCacheRepository repository;

    @MockitoSpyBean
    private ServiceCachingProperty property;

    @MockitoSpyBean
    private FxRateServiceFallbackService fxRateServiceFallbackService;

    @Autowired
    private FxRateCacheISO iso;





    private FxRateGetResponse fxRateGetResponse(String id,
                                               LocalDateTime timestamp,
                                                CurrencyCode quote) {
        FxRateGetResponse fxRateGetResponse = new FxRateGetResponse(
                id, BigDecimal.ONE, BigDecimal.TEN,
                BigDecimal.ZERO, BigDecimal.TEN,
                CurrencyCode.getBaseCurrency(),
                quote,
                timestamp
        );

        return fxRateGetResponse;
    }


    private void fallback(int times) {
        verify(fxRateServiceFallbackService, times(times))
                .fallBackSingleId(anyString());

        verify(fxRateServiceFallbackService, times(times))
                .fallBackSingleId(anyString());

        verify(fxRateServiceFallbackService, times(times))
                .fallBackMultiExplicted(anyList());
    }

    @BeforeEach
    public void setUpEach() {
        doReturn(true)
                .when(property)
                .isEnabled();
    }


    @Test
    public void shouldCachedSingle() {
        var response = fxRateGetResponse(UUID.randomUUID().toString(),
                LocalDateTime.now().plusDays(15),
                CurrencyCode.DZD);

        doReturn(Mono.just(response))
                .when(fxRateServiceController)
                .getLatestFxRate(any(FxRateGetLatestRequest.class));

        var fxRate = fxRateServiceController
                .getLatestFxRateWithForcedFallback(
                        new FxRateGetLatestRequest(
                                response.getBaseCurrency(),
                                response.getQuoteCurrency()
                        )
                ).block();

        var cached = repository
                .findById(response.getFxRateId()).block();
        Assertions.assertNotNull(cached);
        Assertions.assertEquals(cached.getId(), response.getFxRateId());

        fallback(0);
    }

    @Test
    public void shouldCachedSingleWithId() {
        var response = fxRateGetResponse(UUID.randomUUID().toString(),
                LocalDateTime.now().plusMinutes(55),
                CurrencyCode.CAD);

        doReturn(Mono.just(response))
                .when(fxRateServiceController)
                .getById(any(FxRateGetByIdRequest.class));

        var fxRate = fxRateServiceController
                .getByIdWithForcedFallback(
                        new FxRateGetByIdRequest(
                                response.getFxRateId()
                        )
                ).block();

        var cached = repository
                .findById(response.getFxRateId()).block();
        Assertions.assertNotNull(cached);
        Assertions.assertEquals(cached.getId(), response.getFxRateId());

        fallback(0);
    }




    @Test
    public void shouldCachedMany() {
        String id = UUID.randomUUID().toString();
        String id2 = UUID.randomUUID().toString();
        var response = fxRateGetResponse(id, LocalDateTime.now()
                        .plusMinutes(10),
                CurrencyCode.THB);
        var response2 = fxRateGetResponse(id2, LocalDateTime.now()
                .plusMinutes(15), CurrencyCode.ANG);

        var group = new FxRateMultiGetExplictedResponse(
                Map.of(
                        response.getBaseCurrency().name() +
                                response.getQuoteCurrency().name(), response,
                        response2.getBaseCurrency().name() +
                                response2.getQuoteCurrency().name(), response2
                )
        );

        doReturn(Mono.just(group))
                .when(fxRateServiceController)
                .multiGetLatestFxRateExplicted(
                        any(FxRateMultiGetLatestRequest.class));

        var multiFxRates = fxRateServiceController
                .multiGetLatestFxRateExplictedWithForcedFallback(
                        new FxRateMultiGetLatestRequest(
                                List.of(
                                        new CurrencyPairData(response.getBaseCurrency(),
                                                response.getQuoteCurrency()),
                                        new CurrencyPairData(response2.getBaseCurrency(),
                                                response2.getQuoteCurrency())
                                )
                        )
                ).block();


        var cached = repository
                .findById(response.getFxRateId()).block();
        var cached2 = repository
                .findById(response2.getFxRateId()).block();
        Assertions.assertNotNull(cached, "first");
        Assertions.assertNotNull(cached2, "second");

        Assertions.assertEquals(cached.getId(), response.getFxRateId());
        Assertions.assertEquals(cached2.getId(), response2.getFxRateId());


        fallback(0);

    }


    @Test
    public void shouldGetFallbackCache() {
        var cache = iso.fxRateCache(UUID.randomUUID().toString(),
                LocalDateTime.now().plusDays(1),
                CurrencyCode.CLP);

        var fallback = fxRateServiceFallbackService
                .fallBackSingle(cache.getBaseCurrency(),
                        cache.getQuoteCurrency())
                .block();

        Assertions.assertNotNull(fallback);
        Assertions.assertEquals(fallback.getFxRateId(), cache.getId());
    }

    @Test
    public void shouldGetFallbackCacheId() {
        var cache = iso.fxRateCache(UUID.randomUUID().toString(),
                LocalDateTime.now().plusDays(2),
                CurrencyCode.BOB);

        var fallback = fxRateServiceFallbackService
                .fallBackSingleId(cache.getId())
                .block();

        Assertions.assertNotNull(fallback);
        Assertions.assertEquals(fallback.getFxRateId(), cache.getId());
    }

    @Test
    public void shouldGetFallbackCacheManyExplicted() {
        var cache = iso.fxRateCache(UUID.randomUUID().toString(),
                LocalDateTime.now().plusDays(3),
                CurrencyCode.EGP);
        var cache2 = iso.fxRateCache(UUID.randomUUID().toString(),
                LocalDateTime.now().plusDays(4),
                CurrencyCode.BIF);

        var fallbackMap = fxRateServiceFallbackService
                .fallBackMultiExplicted(
                        List.of(
                                new CurrencyPairData(cache.getBaseCurrency(),
                                        cache.getQuoteCurrency()),
                                new CurrencyPairData(cache2.getBaseCurrency(),
                                        cache2.getQuoteCurrency())
                        )
                )
                .block();

        var fallback1 = fallbackMap.getFxRate(cache.getBaseCurrency(),
                cache.getQuoteCurrency());
        var fallback2 = fallbackMap.getFxRate(cache2.getBaseCurrency(),
                cache2.getQuoteCurrency());

        Assertions.assertNotNull(fallback1);
        Assertions.assertNotNull(fallback2);
        Assertions.assertEquals(fallback1.getFxRateId(), cache.getId(), "f1");
        Assertions.assertEquals(fallback2.getFxRateId(), cache2.getId(), "f2");
    }




}
