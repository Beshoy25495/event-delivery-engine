package com.bwagih.deliveryframework.delivery.factory;

import com.bwagih.deliveryframework.delivery.strategy.DeliveryChannel;
import com.bwagih.deliveryframework.shared.enums.ChannelType;
import com.bwagih.deliveryframework.shared.exception.DeliveryException;
import com.bwagih.deliveryframework.shared.exception.ErrorCode;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ChannelFactory {
    private final Map<ChannelType, DeliveryChannel> channels;

    public ChannelFactory(List<DeliveryChannel> channels) {
        this.channels = channels.stream()
                .collect(Collectors.toMap(DeliveryChannel::channelType, Function.identity()));
    }

    public DeliveryChannel resolve(ChannelType type) {
        DeliveryChannel ch = channels.get(type);
        if (ch == null) throw new DeliveryException(ErrorCode.INTERNAL_ERROR, "No channel for: " + type);
        return ch;
    }
}
