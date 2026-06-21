package com.bwagih.deliveryframework.delivery.strategy;

import com.bwagih.deliveryframework.domain.entity.DeliveryEndpointEntity;
import com.bwagih.deliveryframework.domain.entity.DeliveryEventEntity;
import com.bwagih.deliveryframework.shared.enums.ChannelType;

public interface DeliveryChannel {
    ChannelType channelType();
    void send(DeliveryEventEntity event, DeliveryEndpointEntity endpoint);
}
