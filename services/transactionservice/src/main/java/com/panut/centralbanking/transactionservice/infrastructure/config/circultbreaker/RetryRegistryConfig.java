package com.panut.centralbanking.transactionservice.infrastructure.config.circultbreaker;


import com.panut.centralbanking.transactionservice.api.service.account.AccountServiceController;
import com.panut.centralbanking.transactionservice.api.service.fxRate.FxRateServiceController;
import com.panut.centralbanking.transactionservice.api.service.internalaccount.InternalAccountQueryServiceController;
import io.github.resilience4j.bulkhead.BulkheadFullException;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ClientResponse;

import java.time.Duration;

@Configuration
public class RetryRegistryConfig {



    @Bean
    public RetryConfig retryDefault() {
        return RetryConfig.<ClientResponse>custom()
                .maxAttempts(5)
                .waitDuration(Duration.ofMillis(800))
                .ignoreExceptions(BulkheadFullException.class,
                        RequestNotPermitted.class)
                .retryOnResult(a -> a.statusCode().is5xxServerError())
                .build();
    }

    @Bean
    public RetryRegistry defaultRetryRegistry(RetryConfig retryDefault) {
        RetryRegistry registry = RetryRegistry
                .of(retryDefault);

        registry.retry(AccountServiceController.registryName);
        registry.retry(FxRateServiceController.registryName);
        registry.retry(InternalAccountQueryServiceController.registryName);

        return registry;
    }
}
