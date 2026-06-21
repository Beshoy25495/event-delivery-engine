package com.bwagih.deliveryframework.domain.entity;

import com.bwagih.deliveryframework.shared.constants.ColumnConstants;
import com.bwagih.deliveryframework.shared.constants.TableConstants;
import com.bwagih.deliveryframework.shared.enums.ChannelType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = TableConstants.DELIVERY_DLQ, indexes = {
    @Index(name = "idx_dlq_replayed_at",  columnList = "REPLAYED_AT"),
    @Index(name = "idx_dlq_endpoint_id",  columnList = "ENDPOINT_ID, DEAD_AT")
})
public class DeadLetterEventEntity extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = ColumnConstants.ORIGINAL_EVENT_ID, nullable = false, updatable = false,
                foreignKey = @ForeignKey(name = "FK_DLQ_EVENT"))
    private DeliveryEventEntity originalEvent;

    @Column(name = ColumnConstants.ENDPOINT_ID, nullable = false, updatable = false, length = 100)
    private String endpointId;

    @Column(name = ColumnConstants.EVENT_TYPE, nullable = false, updatable = false, length = 255)
    private String eventType;

    @Column(name = ColumnConstants.PAYLOAD, nullable = false, columnDefinition = "TEXT", updatable = false)
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(name = ColumnConstants.CHANNEL_TYPE, nullable = false, updatable = false, length = 50)
    private ChannelType channel;

    @Column(name = ColumnConstants.TOTAL_ATTEMPTS, nullable = false, updatable = false)
    private int totalAttempts;

    @Column(name = ColumnConstants.ERROR_MESSAGE, length = 2000, updatable = false)
    private String lastErrorMessage;

    @Column(name = ColumnConstants.HTTP_STATUS, updatable = false)
    private Integer lastHttpStatus;

    @Column(name = ColumnConstants.DEAD_AT, nullable = false, updatable = false)
    private Instant deadAt;

    @Column(name = ColumnConstants.REPLAYED_AT)
    private Instant replayedAt;
}
