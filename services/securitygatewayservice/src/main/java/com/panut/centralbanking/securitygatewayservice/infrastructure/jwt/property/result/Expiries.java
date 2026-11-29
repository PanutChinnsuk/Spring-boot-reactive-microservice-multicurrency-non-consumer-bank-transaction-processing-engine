package com.panut.centralbanking.securitygatewayservice.infrastructure.jwt.property.result;

import java.time.Instant;
import java.time.LocalDateTime;

public record Expiries(LocalDateTime server,
                       Instant token) {
}
