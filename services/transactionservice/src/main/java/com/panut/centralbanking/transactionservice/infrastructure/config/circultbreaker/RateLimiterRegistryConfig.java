package com.panut.centralbanking.transactionservice.infrastructure.config.circultbreaker;


import com.panut.centralbanking.transactionservice.api.service.account.AccountServiceController;
import com.panut.centralbanking.transactionservice.api.service.fxRate.FxRateServiceController;
import com.panut.centralbanking.transactionservice.api.service.internalaccount.InternalAccountQueryServiceController;
import io.github.resilience4j.bulkhead.ThreadPoolBulkheadConfig;
import io.github.resilience4j.bulkhead.ThreadPoolBulkheadRegistry;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class RateLimiterRegistryConfig {



    @Bean
    public RateLimiterConfig rateLimiterDefault() {
        return RateLimiterConfig.custom()
                .limitForPeriod(50)
                .limitRefreshPeriod(Duration.ofSeconds(3))
                .timeoutDuration(Duration.ofSeconds(1))
                .build();
    }

    @Bean
    public RateLimiterRegistry defaultRateLimiterRegistry(
            RateLimiterConfig rateLimiterDefault) {
        RateLimiterRegistry registry = RateLimiterRegistry
                .of(rateLimiterDefault);

        registry.rateLimiter(AccountServiceController.registryName);
        registry.rateLimiter(FxRateServiceController.registryName);
        registry.rateLimiter(InternalAccountQueryServiceController.registryName);

        return registry;
    }
}
