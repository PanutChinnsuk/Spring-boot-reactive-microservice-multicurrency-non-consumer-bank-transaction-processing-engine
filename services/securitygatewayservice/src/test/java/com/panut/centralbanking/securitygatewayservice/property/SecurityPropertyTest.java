package com.panut.centralbanking.securitygatewayservice.property;

import com.panut.centralbanking.securitygatewayservice.IntegrationDevTest;
import com.panut.centralbanking.securitygatewayservice.infrastructure.jwt.property.SecurityProperty;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class SecurityPropertyTest implements IntegrationDevTest {
    @Autowired
    private SecurityProperty property;


    @Test
    public void shouldApplied() {
        Assertions.assertNotNull(property.getApiKey(), "null");
        Assertions.assertTrue(!property.getApiKey().isEmpty());
        Assertions.assertTrue(property.getHourOffset() > 0);
    }
}
