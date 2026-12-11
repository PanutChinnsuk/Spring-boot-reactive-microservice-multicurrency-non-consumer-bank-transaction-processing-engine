package com.panut.centralbanking.transactionservice.infrastructure.config.circultbreaker;

import com.panut.centralbanking.transactionservice.api.service.account.AccountServiceController;
import com.panut.centralbanking.transactionservice.api.service.fxRate.FxRateServiceController;
import com.panut.centralbanking.transactionservice.api.service.internalaccount.InternalAccountQueryServiceController;
import io.github.resilience4j.bulkhead.BulkheadFullException;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class CircuitBreakerRegistryConfig {


    @Bean
    public CircuitBreakerConfig circuitDefault() {
        return CircuitBreakerConfig.custom()
                .failureRateThreshold(20f)
                .slowCallRateThreshold(50f)
                .slowCallDurationThreshold(Duration.ofSeconds(5))
                .ignoreExceptions(BulkheadFullException.class,
                        RequestNotPermitted.class)
                .build();
    }

    @Bean
    public CircuitBreakerRegistry defaultCircuitRegistry(
            CircuitBreakerConfig circuitDefault) {
        CircuitBreakerRegistry registry = CircuitBreakerRegistry
                .of(circuitDefault);

        registry.circuitBreaker(AccountServiceController.registryName);
        registry.circuitBreaker(FxRateServiceController.registryName);
        registry.circuitBreaker(InternalAccountQueryServiceController.registryName);

        return registry;

    }
}
