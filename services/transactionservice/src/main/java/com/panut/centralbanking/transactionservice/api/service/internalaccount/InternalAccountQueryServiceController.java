package com.panut.centralbanking.transactionservice.api.service.internalaccount;

import com.panut.centralbanking.appcore.client.Retrieves;
import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.appcore.servicemaps.map.InternalAccountsService;
import com.panut.centralbanking.transactionservice.api.service.internalaccount.response.GetFxInternalAccountResponse;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import io.github.resilience4j.reactor.retry.RetryOperator;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class InternalAccountQueryServiceController {
    private final WebClient internalAccountServiceWebClient;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;
    public static final String registryName = "internalAccountQueryService";

    public InternalAccountQueryServiceController(WebClient internalAccountServiceWebClient,
                                                 CircuitBreakerRegistry defaultCircuitRegistry,
                                                 RetryRegistry defaultRetryRegistry) {
        this.internalAccountServiceWebClient = internalAccountServiceWebClient;
        this.circuitBreaker = defaultCircuitRegistry
                .circuitBreaker(registryName);
        this.retry = defaultRetryRegistry
                .retry(registryName);
    }

    private String LOG_NAME = "InteralAccountQueryService ";

    public Mono<GetFxInternalAccountResponse> getFxInternalAccounts() {
        return Retrieves.doRequest(internalAccountServiceWebClient,
                InternalAccountsService.GET_FX_INTERNAL_ACCOUNTS_FULL_PATH,
                BusinessException.class,
                LOG_NAME + "getFxInternalAccounts",
                GetFxInternalAccountResponse.class)
                .transformDeferred(CircuitBreakerOperator
                        .of(circuitBreaker))
                .transformDeferred(RetryOperator.of(retry));
    }
}
