package com.panut.centralbanking.securitygatewayservice.property;

import com.panut.centralbanking.securitygatewayservice.IntegrationDevTest;
import com.panut.centralbanking.securitygatewayservice.infrastructure.jwt.property.AccessProperty;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class AccessPropertyTest implements IntegrationDevTest {
    @Autowired
    private AccessProperty property;

    @Test
    public void shouldApplied() {
        Assertions.assertTrue(property.getMinutes() > 0);
    }
}
