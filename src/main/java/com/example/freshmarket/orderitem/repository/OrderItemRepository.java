package com.example.freshmarket.orderitem.repository;

import com.example.freshmarket.orderitem.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
