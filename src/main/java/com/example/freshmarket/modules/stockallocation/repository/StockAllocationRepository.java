package com.example.freshmarket.modules.stockallocation.repository;

import com.example.freshmarket.modules.stockallocation.domain.StockAllocation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockAllocationRepository extends JpaRepository<StockAllocation, Long> {
}
