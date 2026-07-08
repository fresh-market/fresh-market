package com.example.freshmarket.modules.order.domain;

public enum OrderStatus {
    PAYMENT_PENDING,
    PAID,
    PRODUCT_PREPARING,
    SHIPMENT_PREPARING,
    SHIPPING,
    DELIVERED,
    CONFIRMED,
    RETURN_REQUESTED,
    RETURNED,
    EXCHANGE_REQUESTED,
    EXCHANGED,
    CANCELED
}
