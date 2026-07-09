package com.example.freshmarket.modules.shipment.domain;

// OUTBOUND = 출고/재배송(창고 -> 고객), INBOUND = 회수(고객 -> 창고, 반품/교환)
public enum ShipmentDirection {
    OUTBOUND,
    INBOUND
}
