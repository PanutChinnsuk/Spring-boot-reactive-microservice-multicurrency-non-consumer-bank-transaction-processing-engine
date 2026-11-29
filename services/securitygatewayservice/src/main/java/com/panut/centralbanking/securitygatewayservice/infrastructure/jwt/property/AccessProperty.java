package com.panut.centralbanking.securitygatewayservice.infrastructure.jwt.property;

import com.panut.centralbanking.securitygatewayservice.infrastructure.jwt.property.result.Expiries;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;

@Component
@ConfigurationProperties(prefix = "access.expiry")
@Data
public class AccessProperty {
    private int minutes;



    public Expiries getExpiry() {
        Duration adjusted = Duration.ofMinutes(minutes);

        return new Expiries(LocalDateTime.now()
                .plus(adjusted),
                Instant.now().plus(adjusted));
    }
}
