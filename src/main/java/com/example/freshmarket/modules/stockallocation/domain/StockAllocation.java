package com.example.freshmarket.modules.stockallocation.domain;

import com.example.freshmarket.common.entity.BaseImmutableTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// F11 FEFO 차감 이력: 취소/반품 시 역추적해서 원래 로트로 복원(F16, F17)하기 위해 필요
// V1__init_schema.sql 기준: PK는 stock_allocation_id, lot_id는 stock_lot_id로 통일됨.
// allocated_at 컬럼은 없고 created_at(BaseImmutableTimeEntity)으로 대체.
@Entity
@Table(name = "stock_allocation")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AttributeOverride(name = "id", column = @Column(name = "stock_allocation_id"))
public class StockAllocation extends BaseImmutableTimeEntity {

    @Column(name = "order_item_id", nullable = false)
    private Long orderItemId;

    @Column(name = "stock_lot_id", nullable = false)
    private Long stockLotId;

    @Column(nullable = false)
    private int qty;

    @Builder
    private StockAllocation(Long orderItemId, Long stockLotId, int qty) {
        this.orderItemId = orderItemId;
        this.stockLotId = stockLotId;
        this.qty = qty;
    }
}
