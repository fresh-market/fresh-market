package com.example.freshmarket.modules.order.repository;

import com.example.freshmarket.modules.order.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long>, OrderCustomRepository {
}
