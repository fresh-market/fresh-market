package com.example.freshmarket.modules.stock.domain;

import com.example.freshmarket.common.entity.BaseMutableTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

// V1__init_schema.sql 기준 재작성: 재고 담당 팀원의 실제 엔티티가 아직 없어 order F11 개발을 위해 만든 버전.
// stock_lot 테이블엔 supplier_id 컬럼이 없음(공급처는 product.supplier_id로 조회). PK도 stock_lot_id로 통일됨.
@Entity
@Table(name = "stock_lot")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AttributeOverride(name = "id", column = @Column(name = "stock_lot_id"))
public class StockLot extends BaseMutableTimeEntity {

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "received_date", nullable = false)
    private LocalDate receivedDate;

    // FEFO(유통기한 임박순) 차감 기준 컬럼
    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(name = "initial_qty", nullable = false)
    private int initialQty;

    @Column(name = "available_qty", nullable = false)
    private int availableQty;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StockLotStatus status = StockLotStatus.AVAILABLE;

    @Builder
    private StockLot(Long productId, LocalDate receivedDate, LocalDate expiryDate,
                      int initialQty, int availableQty, StockLotStatus status) {
        this.productId = productId;
        this.receivedDate = receivedDate;
        this.expiryDate = expiryDate;
        this.initialQty = initialQty;
        this.availableQty = availableQty;
        this.status = status != null ? status : StockLotStatus.AVAILABLE;
    }

    public void decreaseAvailableQty(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("차감 수량은 0보다 커야 합니다.");
        }
        if (this.availableQty < qty) {
            throw new IllegalStateException("로트(id=" + getId() + ")의 가용재고가 부족합니다.");
        }
        this.availableQty -= qty;
        if (this.availableQty == 0) {
            this.status = StockLotStatus.SOLD_OUT;
        }
    }

    // Todo: 예외처리
    public void restoreAvailableQty(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("복원 수량은 0보다 커야 합니다.");
        }

        if (this.status == StockLotStatus.DISPOSED) {
            throw new IllegalStateException("로트(id=" + getId() + ")는 이미 폐기되어 복원할 수 없습니다.");
        }

        if (this.availableQty + qty > this.initialQty) {
            throw new IllegalStateException("로트(id=" + getId() + ")의 복원 수량이 입고 수량을 초과합니다.");
        }

        this.availableQty += qty;
        
        if (this.status == StockLotStatus.SOLD_OUT) {
            this.status = StockLotStatus.AVAILABLE;
        }
    }
}
