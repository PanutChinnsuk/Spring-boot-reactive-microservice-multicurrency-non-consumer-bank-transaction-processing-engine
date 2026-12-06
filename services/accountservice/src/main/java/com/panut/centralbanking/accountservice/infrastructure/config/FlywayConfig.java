package com.panut.centralbanking.accountservice.infrastructure.config;


import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;
import org.springframework.boot.r2dbc.autoconfigure.R2dbcProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FlywayConfig {


    @Bean(initMethod = "migrate")
    public Flyway flyway(R2dbcProperties properties) {
        return Flyway.configure()
                .dataSource(properties.getUrl()
                        .replace("r2dbc", "jdbc"),
                        properties.getUsername(),
                        properties.getPassword())
                .batch(true)
                .baselineOnMigrate(true)
                .table("account_service_flyway_history")
                .load();
    }
}
