package com.panut.centralbanking.transactionservice.application.caching;

import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.CurrencyPairData;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateGetResponse;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateMultiGetExplictedResponse;
import com.panut.centralbanking.transactionservice.application.property.ServiceCachingProperty;
import com.panut.centralbanking.transactionservice.infrastructure.model.cache.FxRateCache;
import com.panut.centralbanking.transactionservice.infrastructure.repository.FxRateCacheRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;

@Service
@Slf4j
public class FxRateServiceFallbackService {
    private final FxRateCacheRepository fxRateCacheRepository;
    private final ServiceCachingProperty property;

    public FxRateServiceFallbackService(FxRateCacheRepository fxRateCacheRepository,
                                        ServiceCachingProperty property) {
        this.fxRateCacheRepository = fxRateCacheRepository;
        this.property = property;
    }




    public Mono<FxRateGetResponse> attemptCache(final FxRateGetResponse latestConversion) {
        return Mono.defer(() -> {
            log.info("attempt cache");
            if (!property.isEnabled())
                return Mono.just(latestConversion);

            return fxRateCacheRepository.save(responseToCache(latestConversion))
                    .doOnNext(a -> log.info("Cached latest conversion {}",
                            a.getId()))
                    .thenReturn(latestConversion)
                    .onErrorResume(DataIntegrityViolationException.class,
                            e -> Mono.just(latestConversion));
        });
    }

    public Mono<FxRateMultiGetExplictedResponse> attemptCache(final FxRateMultiGetExplictedResponse response) {
        return Mono.defer(() -> {
            log.info("attempt cache many");

            if (!property.isEnabled())
                return Mono.just(response);

            return fxRateCacheRepository.saveAll(
                            response.getFxRateMap()
                                    .values()
                                    .stream().map(this::responseToCache)
                                    .toList()
                    )
                    .doOnNext(a -> log.info("Cached latest conversion {}",
                            a.getId()))
                    .then(Mono.just(response))
                    .onErrorResume(DataIntegrityViolationException.class,
                            e -> Mono.just(response));
        });
    }



    public Mono<FxRateGetResponse> fallBackSingleId(final String fxRateId) {
        return fxRateCacheRepository.getLatestCacheById(fxRateId,
                        property.getVersion(), LocalDateTime.now())
                .switchIfEmpty(Mono.error(
                        () -> new BusinessException("Cannot do currency conversion at this time.")
                ))
                .doOnNext(a -> log.info("fallBackSingleId"));
    }


    public Mono<FxRateGetResponse> fallBackSingle(final CurrencyCode baseCurrency,
                                            final CurrencyCode quoteCurrency) {
        return get(baseCurrency, quoteCurrency)
                .collectList()
                .map(list -> list.getFirst())
                .switchIfEmpty(Mono.error(
                        () -> new BusinessException("Cannot do currency conversion at this time.")
                ))
                .doOnNext(a -> log.info("fallbackSingle"));
    }

    public Mono<FxRateMultiGetExplictedResponse> fallBackMultiExplicted(final List<CurrencyPairData>
                                                                                currencyPairData) {
        return Flux.fromIterable(currencyPairData)
                .flatMap(data ->
                        get(data.getBaseCurrency(), data.getQuoteCurrency()))
                .collectMap(
                        a -> a.getBaseCurrency().name()
                        + a.getQuoteCurrency().name(),
                        Function.identity()
                )
                .map(map ->
                        new FxRateMultiGetExplictedResponse(map))
                .switchIfEmpty(Mono.error(
                        () -> new BusinessException("Cannot do currency conversion at this time.")
                ))
                .doOnNext(a -> log.info("fallBackMulti"));
    }



    private Flux<FxRateGetResponse> get(final CurrencyCode baseCurrency,
                                            final CurrencyCode quoteCurrency) {
        return fxRateCacheRepository.getLatestCache(baseCurrency, quoteCurrency,
                property.getVersion(), LocalDateTime.now());
    }

    private FxRateCache responseToCache(final FxRateGetResponse latestConversion) {
        return FxRateCache.builder()
                .from(latestConversion)
                .cacheVersion(property.getVersion())
                .expiresAt(property.getExpiry())
                .build();
    }
}
