package com.bwagih.deliveryframework.domain.entity;

import com.bwagih.deliveryframework.shared.constants.ColumnConstants;
import com.bwagih.deliveryframework.shared.constants.TableConstants;
import com.bwagih.deliveryframework.shared.enums.DeliveryStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = TableConstants.DELIVERY_ATTEMPT, indexes = {
    @Index(name = "idx_attempt_event_id",   columnList = "EVENT_ID, ATTEMPT_NUMBER"),
    @Index(name = "idx_attempt_endpoint_id", columnList = "ENDPOINT_ID, CREATED_AT")
})
public class DeliveryAttemptEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = ColumnConstants.EVENT_ID, nullable = false, updatable = false,
                foreignKey = @ForeignKey(name = "FK_ATTEMPT_EVENT"))
    private DeliveryEventEntity event;

    @Column(name = ColumnConstants.ENDPOINT_ID, nullable = false, updatable = false, length = 100)
    private String endpointId;

    @Column(name = ColumnConstants.ATTEMPT_NUMBER, nullable = false, updatable = false)
    private int attemptNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = ColumnConstants.STATUS, nullable = false, updatable = false, length = 50)
    private DeliveryStatus status;

    @Column(name = ColumnConstants.HTTP_STATUS, updatable = false)
    private Integer httpStatus;

    @Column(name = ColumnConstants.ERROR_MESSAGE, length = 2000, updatable = false)
    private String errorMessage;

    @Column(name = ColumnConstants.DURATION_MS, updatable = false)
    private Long durationMs;
}
