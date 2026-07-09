package com.example.freshmarket.modules.shipment.domain;

import com.example.freshmarket.common.entity.BaseMutableTimeEntity;
import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import com.example.freshmarket.modules.shipment.dto.ShippingRequest;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// V1__init_schema.sql 기준. claim/order는 다른 도메인 소유라 연관관계(@ManyToOne) 대신 id 필드로만 참조한다.
@Entity
@Table(name = "shipment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AttributeOverride(name = "id", column = @Column(name = "shipment_id"))
public class Shipment extends BaseMutableTimeEntity {

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    // 반품/교환 회수, 재배송 시 연결. 일반 출고는 null.
    @Column(name = "claim_id")
    private Long claimId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ShipmentDirection direction = ShipmentDirection.OUTBOUND;

    @Column(length = 50)
    private String carrier;

    @Column(name = "tracking_no", length = 50)
    private String trackingNo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ShipmentStatus status = ShipmentStatus.PREPARING;

    @Column(name = "shipped_at")
    private LocalDateTime shippedAt;

    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;

    @Builder
    private Shipment(Long orderId, Long claimId, ShipmentDirection direction, String carrier,
                      String trackingNo, ShipmentStatus status,
                      LocalDateTime shippedAt, LocalDateTime deliveredAt) {
        this.orderId = orderId;
        this.claimId = claimId;
        this.direction = direction != null ? direction : ShipmentDirection.OUTBOUND;
        this.carrier = carrier;
        this.trackingNo = trackingNo;
        this.status = status != null ? status : ShipmentStatus.PREPARING;
        this.shippedAt = shippedAt;
        this.deliveredAt = deliveredAt;
    }

    public void markAsShipped(ShippingRequest request) {
        if (this.status != ShipmentStatus.PREPARING) {
            throw new BusinessException(ErrorCode.INVALID_SHIPMENT_STATUS);
        }

        this.carrier = request.carrier();
        this.trackingNo = request.trackingNo();
        this.direction = ShipmentDirection.OUTBOUND;
        this.status = ShipmentStatus.SHIPPING;
        this.shippedAt = LocalDateTime.now();
    }

    public void markAsDelivered() {
        if (this.status != ShipmentStatus.SHIPPING) {
            throw new BusinessException(ErrorCode.INVALID_SHIPMENT_STATUS);
        }

        this.status = ShipmentStatus.DELIVERED;
        this.deliveredAt = LocalDateTime.now();
    }
}
