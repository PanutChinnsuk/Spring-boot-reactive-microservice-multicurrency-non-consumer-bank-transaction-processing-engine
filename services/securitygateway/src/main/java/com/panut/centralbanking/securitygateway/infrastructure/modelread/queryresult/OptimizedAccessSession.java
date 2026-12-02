package com.panut.centralbanking.securitygateway.infrastructure.modelread.queryresult;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OptimizedAccessSession {
    private String userId;
    private Boolean revoked;
    private LocalDateTime expiresAt;
    private Long version;
}
