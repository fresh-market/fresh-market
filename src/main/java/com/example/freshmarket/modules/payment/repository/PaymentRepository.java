package com.example.freshmarket.modules.payment.repository;

import com.example.freshmarket.modules.payment.domain.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long>, PaymentCustomRepository {

    Optional<Payment> findByOrderId(Long orderId);
}
