package com.bwagih.deliveryframework.audit.mapper;

import com.bwagih.deliveryframework.domain.entity.DeliveryAttemptEntity;
import com.bwagih.deliveryframework.shared.dto.response.AttemptResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.List;

@Mapper(componentModel = "spring")
public interface AuditMapper {
    @Mapping(source = "event.id", target = "eventId")
    AttemptResponse toResponse(DeliveryAttemptEntity entity);
    List<AttemptResponse> toResponseList(List<DeliveryAttemptEntity> entities);
}
