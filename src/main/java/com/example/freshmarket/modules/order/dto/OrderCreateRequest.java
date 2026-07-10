package com.example.freshmarket.modules.order.dto;

import com.example.freshmarket.modules.payment.domain.PaymentMethod;
import jakarta.validation.constraints.NotNull;

public record OrderCreateRequest(@NotNull Long addressId, @NotNull PaymentMethod paymentMethod) {
}
