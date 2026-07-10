package com.example.freshmarket.modules.order.repository;

import com.example.freshmarket.modules.order.domain.Order;
import com.example.freshmarket.modules.payment.domain.Payment;

import java.lang.ScopedValue;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderCustomRepository {

    List<Long> findExpiredPendingOrderIds();

    Optional<Order> findByIdForUpdate(Long orderId);
}
