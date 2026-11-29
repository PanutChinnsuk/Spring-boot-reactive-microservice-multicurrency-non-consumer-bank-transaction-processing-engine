package com.panut.centralbanking.securitygatewayservice.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;

@Configuration
public class SecurityConfig {


    @Bean
    public SecurityWebFilterChain security(ServerHttpSecurity http) {
        return http.securityContextRepository(NoOpServerSecurityContextRepository
                .getInstance())
                .csrf(csrf -> csrf.disable())
                .authorizeExchange(auth -> auth
                        .anyExchange().authenticated())
                .formLogin(login -> login.disable())
                .logout(logout -> logout.disable())
                .build();
    }
}
