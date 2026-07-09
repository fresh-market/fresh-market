package com.example.freshmarket.modules.shipment.dto;

import jakarta.validation.constraints.NotNull;

public record ShippingRequest(@NotNull String carrier, @NotNull String trackingNo) {
}
