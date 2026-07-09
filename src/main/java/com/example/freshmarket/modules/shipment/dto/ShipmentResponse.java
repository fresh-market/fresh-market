package com.example.freshmarket.modules.shipment.dto;

import com.example.freshmarket.modules.shipment.domain.Shipment;
import com.example.freshmarket.modules.shipment.domain.ShipmentDirection;
import com.example.freshmarket.modules.shipment.domain.ShipmentStatus;

import java.time.LocalDateTime;

public record ShipmentResponse(Long shipmentId,
                               Long orderId,
                               Long claimId,
                               ShipmentDirection direction,
                               String carrier,
                               String trackingNo,
                               ShipmentStatus status,
                               LocalDateTime shippedAt,
                               LocalDateTime deliveredAt) {

    public static ShipmentResponse from(Shipment shipment) {
        return new ShipmentResponse(
                shipment.getId(),
                shipment.getOrderId(),
                shipment.getClaimId(),
                shipment.getDirection(),
                shipment.getCarrier(),
                shipment.getTrackingNo(),
                shipment.getStatus(),
                shipment.getShippedAt(),
                shipment.getDeliveredAt()
        );
    }
}
