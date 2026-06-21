package com.bwagih.deliveryframework.domain.entity;

import com.bwagih.deliveryframework.shared.constants.ColumnConstants;
import com.bwagih.deliveryframework.shared.constants.TableConstants;
import com.bwagih.deliveryframework.shared.enums.ChannelType;
import com.bwagih.deliveryframework.shared.enums.SignatureAlgorithm;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = TableConstants.DELIVERY_ENDPOINT)
public class DeliveryEndpointEntity extends BaseEntity {

    @Column(name = ColumnConstants.CUSTOMER_ID, nullable = false, length = 100)
    private String customerId;

    @Column(name = ColumnConstants.NAME, nullable = false, length = 255)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = ColumnConstants.CHANNEL_TYPE, nullable = false, length = 50)
    private ChannelType channel;

    @Column(name = ColumnConstants.TARGET_ADDRESS, nullable = false, length = 2000)
    private String targetAddress;

    @Column(name = ColumnConstants.SECRET, length = 500)
    private String secret;

    @Enumerated(EnumType.STRING)
    @Column(name = ColumnConstants.SIGNATURE_ALGORITHM, length = 50)
    private SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HMAC_SHA256;

    @Column(name = ColumnConstants.ENABLED, nullable = false)
    private boolean enabled = true;

    @OneToMany(mappedBy = "endpoint", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<DeliveryEventEntity> events = new ArrayList<>();
}
