package com.example.freshmarket.order.dto;

import com.example.freshmarket.payment.PaymentMethod;
import jakarta.validation.constraints.NotNull;

public record OrderCreateRequest(@NotNull Long addressId, @NotNull PaymentMethod paymentMethod) {
}
