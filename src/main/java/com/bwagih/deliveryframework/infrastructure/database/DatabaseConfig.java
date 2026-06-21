package com.bwagih.deliveryframework.infrastructure.database;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

/**
 * DatabaseConfig
 *
 * Infrastructure configuration for database access utilities.
 *
 * Provides a JdbcTemplate bean used by health checks and diagnostic
 * queries that need raw JDBC access outside the JPA layer.
 *
 * The DataSource bean is auto-configured by Spring Boot from
 * spring.datasource.* properties.
 */
@Configuration
public class DatabaseConfig {

    /**
     * JdbcTemplate for lightweight queries (e.g. SELECT 1 health checks).
     * Uses the auto-configured DataSource — no manual connection setup needed.
     */
    @Bean
    public JdbcTemplate deliveryJdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}
