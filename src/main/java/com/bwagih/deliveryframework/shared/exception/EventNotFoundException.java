package com.bwagih.deliveryframework.shared.exception;
public class EventNotFoundException extends DeliveryException {
    public EventNotFoundException(String eventId) {
        super(ErrorCode.EVENT_NOT_FOUND, "Event not found: " + eventId);
    }
}
