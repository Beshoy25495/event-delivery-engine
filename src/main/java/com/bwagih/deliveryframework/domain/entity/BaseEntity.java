package com.bwagih.deliveryframework.domain.entity;

import com.bwagih.deliveryframework.shared.constants.ColumnConstants;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import java.io.Serializable;
import java.time.Instant;

@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity implements java.io.Serializable {

    @Id
    @Column(name = ColumnConstants.ID, nullable = false, updatable = false)
    private String id;

    @CreatedDate
    @Column(name = ColumnConstants.CREATED_AT, nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = ColumnConstants.UPDATED_AT, nullable = false)
    private Instant updatedAt;

    @CreatedBy
    @Column(name = ColumnConstants.CREATED_BY, updatable = false, length = 100)
    private String createdBy;

    @LastModifiedBy
    @Column(name = ColumnConstants.UPDATED_BY, length = 100)
    private String updatedBy;

    @Version
    @Column(name = ColumnConstants.VERSION, nullable = false)
    private Long version = 0L;
}
