package com.example.freshmarket.modules.product.repository;

import com.example.freshmarket.modules.product.domain.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
}