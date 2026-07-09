package com.example.freshmarket.modules.order.repository;

import com.example.freshmarket.modules.payment.domain.Payment;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderCustomRepository {

    List<Payment> findExpiredPendingPayments();
}
