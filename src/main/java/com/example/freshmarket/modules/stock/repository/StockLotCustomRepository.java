package com.example.freshmarket.modules.stock.repository;

import com.example.freshmarket.modules.stock.domain.StockLot;

import java.util.List;

public interface StockLotCustomRepository {

    List<StockLot> findAvailableLots(Long productId);   // Todo: N+1
    List<StockLot> findAvailableLots(List<Long> productIds);
}
