package com.panut.centralbanking.transactionservice.api.service.account;

import com.panut.centralbanking.appcore.client.Retrieves;
import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.appcore.servicemaps.map.AccountService;
import com.panut.centralbanking.transactionservice.api.service.account.request.GetAccountsInfoForTransactionRequest;
import com.panut.centralbanking.transactionservice.api.service.account.request.VerifyAccountsStateRequest;
import com.panut.centralbanking.transactionservice.api.service.account.response.GetAccountsInfoForTransactionResponse;
import io.github.resilience4j.bulkhead.Bulkhead;
import io.github.resilience4j.bulkhead.BulkheadRegistry;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.reactor.bulkhead.operator.BulkheadOperator;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import io.github.resilience4j.reactor.ratelimiter.operator.RateLimiterOperator;
import io.github.resilience4j.reactor.retry.RetryOperator;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class AccountServiceController {
    private final WebClient accountServiceWebClient;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;
    private final Bulkhead bulkHead;
    private final RateLimiter rateLimiter;
    public static final String registryName = "accountService";

    public AccountServiceController(WebClient accountServiceWebClient,
                                    CircuitBreakerRegistry defaultCircuitRegistry,
                                    RetryRegistry defaultRetryRegistry,
                                    BulkheadRegistry defaultBulkHeadRegistry,
                                    RateLimiterRegistry defaultRateLimiterRegistry) {
        this.accountServiceWebClient = accountServiceWebClient;
        this.circuitBreaker = defaultCircuitRegistry
                .circuitBreaker(registryName);
        this.retry = defaultRetryRegistry
                .retry(registryName);
        this.bulkHead = defaultBulkHeadRegistry
                .bulkhead(registryName);
        this.rateLimiter = defaultRateLimiterRegistry
                .rateLimiter(registryName);
    }

    private String LOG_NAME = "AccountService ";

    ParameterizedTypeReference<CommonResult<GetAccountsInfoForTransactionResponse>>
            getAccountsInfoForTransactionResponseType =
            new ParameterizedTypeReference<CommonResult<GetAccountsInfoForTransactionResponse>>() {};



    public Mono<CommonResult> verifyAccountStates(final VerifyAccountsStateRequest r) {
        return Retrieves.doRequest(accountServiceWebClient,
                AccountService.ACCOUNTS_STATE_VERIFY_FULL_PATH,
                r,
                BusinessException.class,
                LOG_NAME + "verifyAccountStates")
                .transformDeferred(BulkheadOperator.of(bulkHead))
                .transformDeferred(RateLimiterOperator.of(rateLimiter))
                .transformDeferred(CircuitBreakerOperator.of(circuitBreaker))
                .transformDeferred(RetryOperator.of(retry));
    }


    public Mono<GetAccountsInfoForTransactionResponse> getAccountsInfoForTransaction(
            final GetAccountsInfoForTransactionRequest r) {
        return Retrieves.doRequest(accountServiceWebClient,
                AccountService.ACCOUNTS_INFO_FOR_TRANSACTION_FULL_PATH,
                r,
                BusinessException.class,
                LOG_NAME + "getAccountsInfoForTransaction",
                        getAccountsInfoForTransactionResponseType)
                .map(result -> result.getOptionalBody())
                .transformDeferred(BulkheadOperator.of(bulkHead))
                .transformDeferred(RateLimiterOperator.of(rateLimiter))
                .transformDeferred(CircuitBreakerOperator.of(circuitBreaker))
                .transformDeferred(RetryOperator.of(retry));
    }


}
