package com.bwagih.deliveryframework.infrastructure.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * DatabaseHealthChecker
 *
 * Verifies database connectivity by running a lightweight validation query.
 *
 * Used by:
 *   - Application startup to fail fast if the DB is unreachable.
 *   - Health check endpoints to report DB status to load balancers.
 *   - Quartz jobs before running large batch operations.
 *
 * The validation query is a no-op SELECT that touches no tables.
 * It returns in microseconds and causes zero lock contention.
 */
@Component
public class DatabaseHealthChecker {

    private static final Logger log = LoggerFactory.getLogger(DatabaseHealthChecker.class);

    private static final String VALIDATION_QUERY = "SELECT 1";

    private final JdbcTemplate jdbcTemplate;

    public DatabaseHealthChecker(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Returns true if the database is reachable and responsive.
     * Never throws — all exceptions are caught and logged.
     */
    public boolean isHealthy() {
        try {
            jdbcTemplate.queryForObject(VALIDATION_QUERY, Integer.class);
            return true;
        } catch (Exception ex) {
            log.error("DatabaseHealthChecker: database unreachable", ex);
            return false;
        }
    }

    /**
     * Returns a structured health status for reporting.
     */
    public DatabaseHealthStatus checkHealth() {
        long startMs = System.currentTimeMillis();
        boolean healthy = isHealthy();
        long durationMs = System.currentTimeMillis() - startMs;

        DatabaseHealthStatus status = new DatabaseHealthStatus();
        status.setHealthy(healthy);
        status.setResponseTimeMs(durationMs);
        status.setStatus(healthy ? "UP" : "DOWN");
        return status;
    }
}
