package com.example.freshmarket.stock.repository;

import com.example.freshmarket.stock.StockLot;

import java.util.List;

public interface StockLotCustomRepository {

    List<StockLot> findAvailableLots(Long productId);

}
