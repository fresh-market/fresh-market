package com.example.freshmarket.stock;

import com.example.freshmarket.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;

// Todo: 재고 담당 팀원 개발 위해 order F11 개발용으로 임시 생성한 엔티티입니다.
// merge할 때 실제 StockLot 엔티티로 합치거나 교체해주세요. (V1__init_schema.sql stock_lot 테이블 기준)
@Entity
@Table(name = "stock_lot")
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AttributeOverride(name = "id", column = @Column(name = "lot_id"))
public class StockLot extends BaseEntity {

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "supplier_id", nullable = false)
    private Long supplierId;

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
    private StockLot(Long productId, Long supplierId, LocalDate receivedDate, LocalDate expiryDate,
                      int initialQty, int availableQty, StockLotStatus status) {
        this.productId = productId;
        this.supplierId = supplierId;
        this.receivedDate = receivedDate;
        this.expiryDate = expiryDate;
        this.initialQty = initialQty;
        this.availableQty = availableQty;
        this.status = status != null ? status : StockLotStatus.AVAILABLE;
    }

    // F11: FEFO 차감. 재고 부족/이미 소진된 로트에 대한 차감을 막는다.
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
}
