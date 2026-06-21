package com.bwagih.deliveryframework.domain.entity;

import com.bwagih.deliveryframework.shared.constants.ColumnConstants;
import com.bwagih.deliveryframework.shared.constants.TableConstants;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = TableConstants.DELIVERY_REPLAY_TASK, indexes = {
    @Index(name = "idx_replay_task_pending",  columnList = "EXECUTED_AT, REQUESTED_AT"),
    @Index(name = "idx_replay_task_event_id", columnList = "EVENT_ID, REQUESTED_AT")
})
public class ReplayTaskEntity extends BaseEntity {

    @Column(name = ColumnConstants.EVENT_ID, nullable = false, updatable = false, length = 100)
    private String eventId;

    @Column(name = ColumnConstants.REASON, length = 500, updatable = false)
    private String reason;

    @Column(name = ColumnConstants.REQUESTED_AT, nullable = false, updatable = false)
    private Instant requestedAt;

    @Column(name = ColumnConstants.EXECUTED_AT)
    private Instant executedAt;
}
