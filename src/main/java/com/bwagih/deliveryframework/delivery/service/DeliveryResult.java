package com.bwagih.deliveryframework.delivery.service;

import lombok.Value;

@Value
public class DeliveryResult {
    boolean success;
    Integer httpStatus;
    String  errorMessage;
    long    durationMs;

    public static DeliveryResult success(Integer httpStatus, long durationMs) {
        return new DeliveryResult(true, httpStatus, null, durationMs);
    }

    public static DeliveryResult failure(Integer httpStatus, String error, long durationMs) {
        return new DeliveryResult(false, httpStatus, error, durationMs);
    }
}
