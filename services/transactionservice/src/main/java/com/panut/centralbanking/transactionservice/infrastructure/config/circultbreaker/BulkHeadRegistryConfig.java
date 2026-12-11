package com.panut.centralbanking.transactionservice.infrastructure.config.circultbreaker;


import com.panut.centralbanking.transactionservice.api.service.account.AccountServiceController;
import com.panut.centralbanking.transactionservice.api.service.fxRate.FxRateServiceController;
import com.panut.centralbanking.transactionservice.api.service.internalaccount.InternalAccountQueryServiceController;
import io.github.resilience4j.bulkhead.BulkheadConfig;
import io.github.resilience4j.bulkhead.BulkheadRegistry;
import io.github.resilience4j.bulkhead.ThreadPoolBulkheadConfig;
import io.github.resilience4j.bulkhead.ThreadPoolBulkheadRegistry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ClientResponse;

import java.time.Duration;

@Configuration
public class BulkHeadRegistryConfig {



    @Bean
    public BulkheadConfig bulkHeadDefault() {
        return BulkheadConfig.custom()
                .maxConcurrentCalls(50)
                .maxWaitDuration(Duration.ofSeconds(1))
                .build();
    }

    @Bean
    public BulkheadRegistry defaultBulkHeadRegistry(
            BulkheadConfig bulkHeadDefault) {
        BulkheadRegistry registry = BulkheadRegistry
                .of(bulkHeadDefault);

        registry.bulkhead(AccountServiceController.registryName);
        registry.bulkhead(FxRateServiceController.registryName);
        registry.bulkhead(InternalAccountQueryServiceController.registryName);

        return registry;
    }
}
