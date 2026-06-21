package com.bwagih.deliveryframework.audit.service;

import com.bwagih.deliveryframework.audit.model.DeliveryAttemptEntity;
import com.bwagih.deliveryframework.audit.model.DeliveryAttemptRecord;
import org.springframework.stereotype.Component;

/**
 * AuditMapper
 *
 * Converts between the JPA entity (DeliveryAttemptEntity) and the
 * read model (DeliveryAttemptRecord) returned to callers.
 *
 * Keeping this conversion in its own class means AuditService stays
 * focused on business logic and the mapping detail is easy to find.
 */
@Component
public class AuditMapper {

    /**
     * Maps a persisted entity to a read-only record for API responses.
     */
    public DeliveryAttemptRecord toRecord(DeliveryAttemptEntity entity) {
        DeliveryAttemptRecord record = new DeliveryAttemptRecord();
        record.setId(entity.getId());
        record.setEventId(entity.getEventId());
        record.setEndpointId(entity.getEndpointId());
        record.setAttemptNumber(entity.getAttemptNumber());
        record.setStatus(entity.getStatus());
        record.setHttpStatus(entity.getHttpStatus());
        record.setErrorMessage(entity.getErrorMessage());
        record.setDurationMs(entity.getDurationMs());
        record.setCreatedAt(entity.getCreatedAt());
        return record;
    }

    /**
     * Builds a new entity ready to be persisted.
     * id and createdAt are set by the caller (AuditService),
     * not by this mapper, so the caller stays in control of IDs.
     */
    public DeliveryAttemptEntity toEntity(DeliveryAttemptRecord record) {
        DeliveryAttemptEntity entity = new DeliveryAttemptEntity();
        entity.setId(record.getId());
        entity.setEventId(record.getEventId());
        entity.setEndpointId(record.getEndpointId());
        entity.setAttemptNumber(record.getAttemptNumber());
        entity.setStatus(record.getStatus());
        entity.setHttpStatus(record.getHttpStatus());
        entity.setErrorMessage(record.getErrorMessage());
        entity.setDurationMs(record.getDurationMs());
        entity.setCreatedAt(record.getCreatedAt());
        return entity;
    }
}
