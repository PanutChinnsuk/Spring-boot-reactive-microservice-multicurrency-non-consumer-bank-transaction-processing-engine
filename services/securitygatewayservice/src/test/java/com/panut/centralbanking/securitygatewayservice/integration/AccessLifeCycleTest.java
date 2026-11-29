package com.panut.centralbanking.securitygatewayservice.integration;

import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.appsecuritycore.signature.jwt.CoreClaims;
import com.panut.centralbanking.securitygatewayservice.IntegrationDevTest;
import com.panut.centralbanking.securitygatewayservice.api.service.request.CreateAccessRequest;
import com.panut.centralbanking.securitygatewayservice.application.access.implement.AccessSessionServiceImpl;
import com.panut.centralbanking.securitygatewayservice.cleanup.RepositoryCleanup;
import com.panut.centralbanking.securitygatewayservice.infrastructure.jwt.JwtService;
import com.panut.centralbanking.securitygatewayservice.infrastructure.jwt.property.SecurityProperty;
import com.panut.centralbanking.securitygatewayservice.infrastructure.repository.AccessSessionRepository;
import com.panut.centralbanking.securitygatewayservice.testrepository.AccessSessionTestRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class AccessLifeCycleTest implements IntegrationDevTest {
    @Autowired
    private AccessSessionServiceImpl service;

    @MockitoSpyBean
    private SecurityProperty property;

    @Autowired
    private AccessSessionTestRepository testRepository;

    @Autowired
    private RepositoryCleanup cleanRepo;

    private String userId = SeededDatabase.ID_USER_1;

    private String testApiKey = "apiKeyapiKeyapiKeyapiKeyapiKeyapiKeyapiKeyapiKeyapiKeyapiKeyapiKeyapiKey";

    private Claims toClaims(String token) {
        return Jwts.parser()
                .verifyWith(JwtService.asSecretKey(property.getApiKey()))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private CreateAccessRequest createAccessRequest() {
        return new CreateAccessRequest(userId,
                "username", List.of("a"));
    }

    @AfterAll
    public void cleanUp() {
        cleanRepo.hardCleanUp(userId);
    }

    @Test
    public void shouldCreate() {
        doReturn(testApiKey)
                .when(property)
                .getApiKey();

        var request = createAccessRequest();

        var result = service
                .createAccess(request).block();
        var claims = toClaims(result.getJwtToken());
        Assertions.assertNotNull(claims.getId(), "claim id");


        var access = testRepository.findById(claims.getId()).block();

        Assertions.assertNotNull(access, "access");
        Assertions.assertTrue(access.getExpiresAt().isAfter(LocalDateTime.now()));
        Assertions.assertEquals(userId, access.getUserId());


        var epoc = claims.getExpiration()
                        .toInstant().getEpochSecond();
        Assertions.assertTrue(epoc > Instant.now().getEpochSecond());


        Assertions.assertEquals(userId,
                claims.get(CoreClaims.USER_ID_CLAIM).toString());
        Assertions.assertEquals(request.getUsername(),
                claims.get(CoreClaims.USER_NAME_CLAIM).toString());

        var authFromToken = claims.get(CoreClaims.USER_AUTHORITIES_CLAIM, List.class);
        Assertions.assertEquals(request.getUserRoles().size(),
                authFromToken.size());


    }
}
