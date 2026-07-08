package com.example.freshmarket.modules.orderitem.repository;

import com.example.freshmarket.modules.orderitem.domain.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
