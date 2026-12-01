package com.panut.centralbanking.securitygatewayservice.infrastructure.jwt;


import com.panut.centralbanking.appsecuritycore.signature.jwt.CoreClaims;
import com.panut.centralbanking.securitygatewayservice.api.service.request.CreateAccessRequest;
import com.panut.centralbanking.securitygatewayservice.infrastructure.jwt.property.AccessProperty;
import com.panut.centralbanking.securitygatewayservice.infrastructure.jwt.property.result.Expiries;
import com.panut.centralbanking.securitygatewayservice.infrastructure.jwt.property.SecurityProperty;
import com.panut.centralbanking.securitygatewayservice.infrastructure.model.AccessSession;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.ZoneOffset;
import java.util.Date;

@Service
public class JwtService {
    private final AccessProperty accessProperty;
    private final SecurityProperty securityProperty;

    public JwtService(AccessProperty accessProperty,
                      SecurityProperty securityProperty) {
        this.accessProperty = accessProperty;
        this.securityProperty = securityProperty;
    }


    public Mono<String> createAccess(final AccessSession access,
                                     final CreateAccessRequest r,
                                     final Expiries expiries) {
        return Mono.defer(() -> {
            var secretKey = asSecretKey(securityProperty.getApiKey());

            var token = Jwts.builder()
                    .expiration(Date.from(expiries.token()))
                    .id(access.getId())
                    .claim(CoreClaims.USER_ID_CLAIM, access.getUserId())
                    .claim(CoreClaims.USER_AUTHORITIES_CLAIM, r.getUserRoles())
                    .claim(CoreClaims.USER_NAME_CLAIM, r.getUsername())
                    .claim(CoreClaims.VERSION, access.getDefaultVersionValue())
                    .signWith(secretKey)
                    .compact();

            return Mono.just(token);
        }).subscribeOn(Schedulers.boundedElastic());
    }

    public static SecretKey asSecretKey(final String any) {
        return Keys.hmacShaKeyFor(any.getBytes(StandardCharsets.UTF_8));
    }
}
