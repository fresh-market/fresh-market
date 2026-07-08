package com.example.freshmarket.modules.stock.repository;

import com.example.freshmarket.modules.stock.domain.StockLot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockLotRepository extends JpaRepository<StockLot, Long>, StockLotCustomRepository {

}
