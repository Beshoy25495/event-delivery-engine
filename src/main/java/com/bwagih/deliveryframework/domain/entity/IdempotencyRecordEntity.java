package com.bwagih.deliveryframework.domain.entity;

import com.bwagih.deliveryframework.shared.constants.ColumnConstants;
import com.bwagih.deliveryframework.shared.constants.TableConstants;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = TableConstants.DELIVERY_IDEMPOTENCY, indexes = {
    @Index(name = "idx_idempotency_key",        columnList = "IDEMPOTENCY_KEY"),
    @Index(name = "idx_idempotency_created_at", columnList = "CREATED_AT")
})
public class IdempotencyRecordEntity extends BaseEntity {

    @Column(name = ColumnConstants.IDEMPOTENCY_KEY, nullable = false, unique = true, length = 255)
    private String idempotencyKey;

    @Column(name = ColumnConstants.EVENT_ID, nullable = false, updatable = false, length = 100)
    private String eventId;
}
