package com.example.freshmarket.modules.payment.repository;

import com.example.freshmarket.modules.payment.domain.Payment;

import java.util.Optional;

public interface PaymentCustomRepository {
    Optional<Payment> findByOrderIdForUpdate(Long orderId);
}
