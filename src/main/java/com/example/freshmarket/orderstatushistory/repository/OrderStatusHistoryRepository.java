package com.example.freshmarket.orderstatushistory.repository;

import com.example.freshmarket.orderstatushistory.OrderStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, Long> {
}
