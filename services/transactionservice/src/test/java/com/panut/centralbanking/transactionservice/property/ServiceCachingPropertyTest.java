package com.panut.centralbanking.transactionservice.property;

import com.panut.centralbanking.transactionservice.IntegrationDevTest;
import com.panut.centralbanking.transactionservice.application.property.ServiceCachingProperty;
import com.panut.centralbanking.transactionservice.infrastructure.config.appsecuritycore.AppSecurityCoreProperty;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.mockito.Mockito.*;

public class ServiceCachingPropertyTest implements IntegrationDevTest {
    @Autowired
    private ServiceCachingProperty property;


    @Test
    public void shouldApply() {
        Assertions.assertTrue(property.getVersion() > 0);
        Assertions.assertTrue(property.getExpiryHours() > 0);

    }
}
