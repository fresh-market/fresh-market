package com.example.freshmarket.modules.product.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.freshmarket.modules.product.domain.Supplier;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    Optional<Supplier> findByName(String name);
}
