package com.example.freshmarket.stock.repository;

import com.example.freshmarket.stock.StockLot;
import com.example.freshmarket.stock.StockLotStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

// Todo: 재고 담당 팀원 개발 위해 order F11 개발용으로 임시 생성: merge할때 실제 코드로 합치시면 됩니다.
public interface StockLotRepository extends JpaRepository<StockLot, Long> {

    // F11 FEFO 조회: 동시 주문으로 인한 오버셀을 막기 위해 비관적 락(FOR UPDATE)으로 조회
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM StockLot s " +
            "WHERE s.productId = :productId AND s.status = :status AND s.availableQty > 0 " +
            "ORDER BY s.expiryDate ASC")
    List<StockLot> findForFefoUpdate(@Param("productId") Long productId,
                                      @Param("status") StockLotStatus status);
}
