package com.panut.centralbanking.transactionservice.infrastructure.config.resilience4j;


import com.panut.centralbanking.transactionservice.api.service.account.AccountServiceController;
import com.panut.centralbanking.transactionservice.api.service.fxRate.FxRateServiceController;
import com.panut.centralbanking.transactionservice.api.service.internalaccount.InternalAccountQueryServiceController;
import io.github.resilience4j.bulkhead.BulkheadConfig;
import io.github.resilience4j.bulkhead.BulkheadRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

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
