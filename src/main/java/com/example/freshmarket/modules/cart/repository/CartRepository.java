package com.example.freshmarket.modules.cart.repository;

import com.example.freshmarket.modules.cart.domain.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Cart, Long> {
}
