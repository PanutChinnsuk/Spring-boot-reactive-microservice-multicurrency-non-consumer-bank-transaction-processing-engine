package com.panut.centralbanking.transactionservice.api.service.fxRate;

import com.panut.centralbanking.appcore.client.Retrieves;
import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.appcore.exceptions.NotFound;
import com.panut.centralbanking.appcore.servicemaps.map.FxRateService;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.FxRateGetByIdRequest;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.FxRateGetLatestRequest;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.FxRateMultiGetLatestRequest;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateGetResponse;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateMultiGetExplictedResponse;
import com.panut.centralbanking.transactionservice.api.service.fxRate.response.FxRateMultiGetResponse;
import com.panut.centralbanking.transactionservice.application.caching.FxRateServiceFallbackService;
import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadRegistry;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import io.github.resilience4j.reactor.retry.RetryOperator;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class FxRateServiceController {
    private final WebClient fxRateServiceWebClient;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;
    public static final String registryName = "fxRateService";

    private final FxRateServiceFallbackService fallbackService;

    public FxRateServiceController(WebClient fxRateServiceWebClient,
                                   CircuitBreakerRegistry defaultCircuitRegistry,
                                   RetryRegistry defaultRetryRegistry,
                                   FxRateServiceFallbackService fallbackService) {
        this.fxRateServiceWebClient = fxRateServiceWebClient;
        this.circuitBreaker = defaultCircuitRegistry
                .circuitBreaker(registryName);
        this.retry = defaultRetryRegistry
                .retry(registryName);
        this.fallbackService = fallbackService;

    }

    ParameterizedTypeReference<CommonResult<FxRateGetResponse>> getFxRateResponseType
            = new ParameterizedTypeReference<CommonResult<FxRateGetResponse>>() {};

    ParameterizedTypeReference<CommonResult<FxRateMultiGetResponse>> multiGetFxRateResponseType
            = new ParameterizedTypeReference<CommonResult<FxRateMultiGetResponse>>() {};

    ParameterizedTypeReference<CommonResult<FxRateMultiGetExplictedResponse>>
            multiGetFxRateExplictedResponseType = new
            ParameterizedTypeReference<CommonResult<FxRateMultiGetExplictedResponse>>() {};

    private final String LOG_NAME = "FxRateService ";

    public Mono<FxRateGetResponse> getLatestFxRate(final FxRateGetLatestRequest r) {
        return Retrieves
                .doRequest(fxRateServiceWebClient,
                        FxRateService.GET_LATEST_FULL_PATH,
                        r,
                        NotFound.class,
                        LOG_NAME + "getLatestFxRate",
                        getFxRateResponseType)
                .map(result -> result.getOptionalBody())
                .transformDeferred(CircuitBreakerOperator
                        .of(circuitBreaker))
                .transformDeferred(RetryOperator.of(retry));
    }



    @Deprecated
    public Mono<FxRateMultiGetResponse> multiGetLatestFxRate(final FxRateMultiGetLatestRequest r) {
        return Retrieves
                .doRequest(fxRateServiceWebClient,
                        FxRateService.MULTI_GET_LATEST_FULL_PATH,
                        r,
                        NotFound.class,
                        LOG_NAME + "multiGetLatestFxRate",
                        multiGetFxRateResponseType)
                .map(result -> result.getOptionalBody())
                .transformDeferred(CircuitBreakerOperator
                        .of(circuitBreaker))
                .transformDeferred(RetryOperator.of(retry));
    }

    public Mono<FxRateMultiGetExplictedResponse> multiGetLatestFxRateExplicted(final FxRateMultiGetLatestRequest r) {
        return Retrieves
                .doRequest(fxRateServiceWebClient,
                        FxRateService.MULTI_GET_LATEST_EXPLICTED_FULL_PATH,
                        r,
                        NotFound.class,
                        LOG_NAME + "multiGetLatestFxRateExplicted",
                        multiGetFxRateExplictedResponseType)
                .map(result -> result.getOptionalBody())
                .transformDeferred(CircuitBreakerOperator
                        .of(circuitBreaker))
                .transformDeferred(RetryOperator.of(retry));

    }


    public Mono<FxRateGetResponse> getById(final FxRateGetByIdRequest r) {
        return Retrieves
                .doRequest(fxRateServiceWebClient,
                        FxRateService.GET_BY_ID_FULL_PATH,
                        r,
                        NotFound.class,
                        LOG_NAME + "getLatestFxRate",
                        getFxRateResponseType)
                .map(result -> result.getOptionalBody())
                .transformDeferred(CircuitBreakerOperator
                        .of(circuitBreaker))
                .transformDeferred(RetryOperator.of(retry));
    }




    public Mono<FxRateGetResponse> getLatestFxRateWithForcedFallback(final FxRateGetLatestRequest r) {
        return getLatestFxRate(r)
                .flatMap(response ->
                        fallbackService.attemptCache(response))
                .onErrorResume(CallNotPermittedException.class, err -> {
                    return fallbackService.fallBackSingle(
                            r.getBaseCurrency(), r.getQuoteCurrency()
                    );
                });

    }

    public Mono<FxRateMultiGetExplictedResponse> multiGetLatestFxRateExplictedWithForcedFallback(
            final FxRateMultiGetLatestRequest r) {
        return multiGetLatestFxRateExplicted(r)
                .flatMap(response ->
                        fallbackService.attemptCache(response))
                .onErrorResume(CallNotPermittedException.class, err -> {
                    return fallbackService.fallBackMultiExplicted(
                            r.getCurrencyPairDataList()
                    );
                });
    }

    public Mono<FxRateGetResponse> getByIdWithForcedFallback(final FxRateGetByIdRequest r) {
        return getById(r)
                .flatMap(response ->
                        fallbackService.attemptCache(response))
                .onErrorResume(CallNotPermittedException.class, err -> {
                    return fallbackService.fallBackSingleId(
                            r.getFxRateId()
                    );
                });
    }

}
