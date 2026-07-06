package com.example.freshmarket.stockallocation.repository;

import com.example.freshmarket.stockallocation.StockAllocation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockAllocationRepository extends JpaRepository<StockAllocation, Long> {
}
