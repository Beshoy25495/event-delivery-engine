package com.bwagih.deliveryframework.shared.exception;
import lombok.Getter;

@Getter
public class DeliveryChannelException extends DeliveryException {
    private final Integer httpStatus;
    public DeliveryChannelException(String message, Integer httpStatus) {
        super(ErrorCode.DELIVERY_CHANNEL_ERROR, message);
        this.httpStatus = httpStatus;
    }
    public DeliveryChannelException(String message, Throwable cause) {
        super(ErrorCode.DELIVERY_CHANNEL_ERROR, message, cause);
        this.httpStatus = null;
    }
}
