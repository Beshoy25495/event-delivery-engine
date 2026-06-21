package com.bwagih.deliveryframework.delivery.model;

/**
 * DeliveryResult
 *
 * Immutable outcome of a single delivery attempt.
 * Returned by DeliveryWorker.attemptDelivery() to DeliveryService,
 * which uses it to update the event status and record the audit entry.
 *
 * Keeping the result as a plain object decouples the attempt execution
 * from the status-update logic — each stays focused on one job.
 */
public class DeliveryResult {

    private final boolean success;
    private final Integer httpStatus;    // null for non-HTTP channels or network errors
    private final String  errorMessage;  // null on success
    private final long    durationMs;

    private DeliveryResult(boolean success, Integer httpStatus, String errorMessage, long durationMs) {
        this.success      = success;
        this.httpStatus   = httpStatus;
        this.errorMessage = errorMessage;
        this.durationMs   = durationMs;
    }

    // ── Static factories ──────────────────────────────────────

    /**
     * Creates a successful result.
     *
     * @param httpStatus HTTP status code returned by the endpoint
     * @param durationMs time the attempt took
     */
    public static DeliveryResult success(Integer httpStatus, long durationMs) {
        return new DeliveryResult(true, httpStatus, null, durationMs);
    }

    /**
     * Creates a failed result.
     *
     * @param httpStatus   HTTP status code if available, null for network errors
     * @param errorMessage description of the failure
     * @param durationMs   time the attempt took before failing
     */
    public static DeliveryResult failure(Integer httpStatus, String errorMessage, long durationMs) {
        return new DeliveryResult(false, httpStatus, errorMessage, durationMs);
    }

    // ── Accessors ─────────────────────────────────────────────

    public boolean isSuccess()        { return success; }
    public Integer getHttpStatus()    { return httpStatus; }
    public String  getErrorMessage()  { return errorMessage; }
    public long    getDurationMs()    { return durationMs; }
}
