package com.example.freshmarket.modules.stock.repository;

import com.example.freshmarket.modules.stock.domain.StockLot;

import java.util.List;

public interface StockLotCustomRepository {

    List<StockLot> findAvailableLots(Long productId);

}
