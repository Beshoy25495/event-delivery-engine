package com.bwagih.deliveryframework.outbox.mapper;

import com.bwagih.deliveryframework.domain.entity.DeliveryEndpointEntity;
import com.bwagih.deliveryframework.domain.entity.DeliveryEventEntity;
import com.bwagih.deliveryframework.shared.dto.response.EndpointResponse;
import com.bwagih.deliveryframework.shared.dto.response.EventResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.List;

@Mapper(componentModel = "spring")
public interface OutboxMapper {
    @Mapping(source = "endpoint.id", target = "endpointId")
    EventResponse toEventResponse(DeliveryEventEntity entity);
    List<EventResponse> toEventResponseList(List<DeliveryEventEntity> entities);
    EndpointResponse toEndpointResponse(DeliveryEndpointEntity entity);
    List<EndpointResponse> toEndpointResponseList(List<DeliveryEndpointEntity> entities);
}
