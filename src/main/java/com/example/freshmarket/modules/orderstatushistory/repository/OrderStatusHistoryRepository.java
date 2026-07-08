package com.example.freshmarket.modules.orderstatushistory.repository;

import com.example.freshmarket.modules.orderstatushistory.domain.OrderStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, Long> {
}
