package com.bwagih.deliveryframework.shared.exception;
import lombok.Getter;

@Getter
public class DuplicateEventException extends DeliveryException {
    private final String idempotencyKey;
    public DuplicateEventException(String idempotencyKey) {
        super(ErrorCode.DUPLICATE_EVENT, "Duplicate idempotency key: " + idempotencyKey);
        this.idempotencyKey = idempotencyKey;
    }
}
