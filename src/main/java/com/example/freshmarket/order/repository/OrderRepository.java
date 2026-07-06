package com.example.freshmarket.order.repository;

import com.example.freshmarket.order.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
