package com.example.freshmarket.modules.product.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.freshmarket.modules.product.domain.StockLot;

public interface StockLotRepository extends JpaRepository<StockLot, Long> {

}
