package com.panut.centralbanking.appsecuritycore.autoconfig;

import com.panut.centralbanking.appsecuritycore.operationsecurity.aspect.handler.ValidateMatchedOperationKeyExpectsMonoAspect;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
public class OperationKeyAspectClassAutoConfiguration {


    @Bean
    public ValidateMatchedOperationKeyExpectsMonoAspect
    validateMatchedOperationKeyExpectsMonoAspect() {
        return new ValidateMatchedOperationKeyExpectsMonoAspect();
    }
}
