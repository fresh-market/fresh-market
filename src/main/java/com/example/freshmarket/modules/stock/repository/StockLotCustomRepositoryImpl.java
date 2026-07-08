package com.example.freshmarket.modules.stock.repository;

import com.example.freshmarket.modules.stock.domain.QStockLot;
import com.example.freshmarket.modules.stock.domain.StockLot;
import com.example.freshmarket.modules.stock.domain.StockLotStatus;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class StockLotCustomRepositoryImpl implements StockLotCustomRepository {

    private final JPAQueryFactory queryFactory;

    @Override
    public List<StockLot> findAvailableLots(Long productId) {

        QStockLot stockLot = QStockLot.stockLot;

        return queryFactory
                .selectFrom(stockLot)
                .where(stockLot.productId.eq(productId),
                        stockLot.status.eq(StockLotStatus.AVAILABLE),
                        stockLot.availableQty.gt(0))
                .orderBy(stockLot.expiryDate.asc())
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .fetch();

    }
}
