package com.bwagih.deliveryframework.infrastructure.database;

/**
 * DatabaseHealthStatus
 *
 * Value object returned by DatabaseHealthChecker.checkHealth().
 * Serialised to JSON for health and readiness endpoints.
 */
public class DatabaseHealthStatus {

    private boolean healthy;
    private long    responseTimeMs;
    private String  status;         // "UP" or "DOWN"

    public DatabaseHealthStatus() {}

    public boolean isHealthy()              { return healthy; }
    public void    setHealthy(boolean v)    { this.healthy = v; }

    public long    getResponseTimeMs()          { return responseTimeMs; }
    public void    setResponseTimeMs(long v)    { this.responseTimeMs = v; }

    public String  getStatus()              { return status; }
    public void    setStatus(String v)      { this.status = v; }
}
