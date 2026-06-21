package com.bwagih.deliveryframework.shared.exception;
public class SignatureException extends DeliveryException {
    public SignatureException(String message) {
        super(ErrorCode.SIGNATURE_ERROR, message);
    }
    public SignatureException(String message, Throwable cause) {
        super(ErrorCode.SIGNATURE_ERROR, message, cause);
    }
}
