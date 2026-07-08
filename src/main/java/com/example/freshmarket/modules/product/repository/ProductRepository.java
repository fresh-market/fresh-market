package com.example.freshmarket.modules.product.repository;

import com.example.freshmarket.modules.product.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
