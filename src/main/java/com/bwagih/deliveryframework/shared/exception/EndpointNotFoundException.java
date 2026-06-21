package com.bwagih.deliveryframework.shared.exception;
public class EndpointNotFoundException extends DeliveryException {
    public EndpointNotFoundException(String endpointId) {
        super(ErrorCode.ENDPOINT_NOT_FOUND, "Endpoint not found: " + endpointId);
    }
}
