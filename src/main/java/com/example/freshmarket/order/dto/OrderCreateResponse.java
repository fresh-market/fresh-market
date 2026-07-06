package com.example.freshmarket.order.dto;

import com.example.freshmarket.order.Order;
import com.example.freshmarket.orderstatushistory.OrderStatus;
import com.example.freshmarket.payment.Payment;
import com.example.freshmarket.payment.PaymentStatus;

import java.time.LocalDateTime;

public record OrderCreateResponse(Long orderId,
                                  String orderNo,
                                  OrderStatus status,
                                  int totalAmount,
                                  PaymentStatus paymentStatus,
                                  LocalDateTime paymentDueAt) {

    public static OrderCreateResponse from(Order order, Payment payment) {
        return new OrderCreateResponse(order.getId(), order.getOrderNo(), order.getStatus(),
                order.getTotalAmount(), payment.getStatus(), payment.getPaymentDueAt());
    }
}
