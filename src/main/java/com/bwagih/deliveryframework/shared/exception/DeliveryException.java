package com.bwagih.deliveryframework.shared.exception;
import lombok.Getter;

@Getter
public class DeliveryException extends RuntimeException {
    private final ErrorCode errorCode;
    public DeliveryException(ErrorCode errorCode) {
        super(errorCode.getDefaultMessage());
        this.errorCode = errorCode;
    }
    public DeliveryException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
    public DeliveryException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
}
