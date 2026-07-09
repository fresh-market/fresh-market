package com.example.freshmarket.modules.shipment.domain;

// V1__init_schema.sql의 shipment_status_code 테이블 기준.
// INBOUND(회수)일 때는 각각 회수준비/회수중/회수완료로 해석한다.
public enum ShipmentStatus {
    PREPARING,
    SHIPPING,
    DELIVERED
}
