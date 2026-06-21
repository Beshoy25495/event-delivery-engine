package com.bwagih.deliveryframework.domain.entity;

import com.bwagih.deliveryframework.shared.constants.ColumnConstants;
import com.bwagih.deliveryframework.shared.constants.TableConstants;
import com.bwagih.deliveryframework.shared.enums.ChannelType;
import com.bwagih.deliveryframework.shared.enums.DeliveryStatus;
import com.bwagih.deliveryframework.shared.enums.RetryStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Formula;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = TableConstants.DELIVERY_EVENT, indexes = {
    @Index(name = "idx_event_status_created",  columnList = "STATUS, CREATED_AT"),
    @Index(name = "idx_event_retry",           columnList = "STATUS, RETRY_STATUS, NEXT_RETRY_AT"),
    @Index(name = "idx_event_endpoint_id",     columnList = "ENDPOINT_ID, CREATED_AT"),
    @Index(name = "idx_event_idempotency_key", columnList = "IDEMPOTENCY_KEY")
})
public class DeliveryEventEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = ColumnConstants.ENDPOINT_ID, nullable = false,
                foreignKey = @ForeignKey(name = "FK_EVENT_ENDPOINT"))
    private DeliveryEndpointEntity endpoint;

    @Column(name = ColumnConstants.EVENT_TYPE, nullable = false, length = 255)
    private String eventType;

    @Column(name = ColumnConstants.PAYLOAD, nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(name = ColumnConstants.CHANNEL_TYPE, nullable = false, length = 50)
    private ChannelType channel;

    @Enumerated(EnumType.STRING)
    @Column(name = ColumnConstants.STATUS, nullable = false, length = 50)
    private DeliveryStatus status = DeliveryStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = ColumnConstants.RETRY_STATUS, nullable = false, length = 50)
    private RetryStatus retryStatus = RetryStatus.NONE;

    @Column(name = ColumnConstants.IDEMPOTENCY_KEY, nullable = false, unique = true, length = 255)
    private String idempotencyKey;

    @Column(name = ColumnConstants.ATTEMPT_NUMBER, nullable = false)
    private int attemptCount = 0;

    @Column(name = ColumnConstants.NEXT_RETRY_AT)
    private Instant nextRetryAt;

    @Column(name = ColumnConstants.METADATA, columnDefinition = "TEXT")
    private String metadataJson;

    @Column(name = ColumnConstants.SEQUENCE_NUMBER, nullable = false)
    private Long sequenceNumber = 0L;

    @Column(name = ColumnConstants.EVENT_VERSION, nullable = false)
    private Long eventVersion = 1L;

    @Formula("(SELECT COUNT(a.ID) FROM DELIVERY_ATTEMPT a WHERE a.EVENT_ID = ID AND a.STATUS = 'FAILED')")
    private Integer failedAttemptCount;

    @OneToMany(mappedBy = "event", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<DeliveryAttemptEntity> attempts = new ArrayList<>();
}
