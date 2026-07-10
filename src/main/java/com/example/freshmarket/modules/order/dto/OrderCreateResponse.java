package com.example.freshmarket.modules.order.dto;

import com.example.freshmarket.modules.order.domain.Order;
import com.example.freshmarket.modules.order.domain.OrderStatus;
import com.example.freshmarket.modules.payment.domain.Payment;
import com.example.freshmarket.modules.payment.domain.PaymentStatus;

import java.time.LocalDateTime;

public record OrderCreateResponse(Long orderId,
                                  String orderNo,
                                  OrderStatus status,
                                  int totalAmount,
                                  PaymentStatus paymentStatus,
                                  LocalDateTime paymentDueDt) {

    public static OrderCreateResponse from(Order order, Payment payment) {
        return new OrderCreateResponse(order.getId(), order.getOrderNo(), order.getStatus(),
                order.getTotalAmount(), payment.getStatus(), payment.getPaymentDueDt());
    }
}
