package com.bwagih.deliveryframework.shared.exception;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    EVENT_NOT_FOUND("EVENT_001", "Event not found", HttpStatus.NOT_FOUND),
    ENDPOINT_NOT_FOUND("ENDPOINT_001", "Endpoint not found", HttpStatus.NOT_FOUND),
    DUPLICATE_EVENT("EVENT_002", "Duplicate idempotency key", HttpStatus.CONFLICT),
    DELIVERY_CHANNEL_ERROR("DELIVERY_001", "Delivery channel failure", HttpStatus.BAD_GATEWAY),
    SIGNATURE_ERROR("SECURITY_001", "HMAC signature error", HttpStatus.INTERNAL_SERVER_ERROR),
    VALIDATION_ERROR("VALIDATION_001", "Request validation failed", HttpStatus.BAD_REQUEST),
    INTERNAL_ERROR("INTERNAL_001", "Internal server error", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String code;
    private final String defaultMessage;
    private final HttpStatus httpStatus;
}
