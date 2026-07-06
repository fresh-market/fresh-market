package com.example.freshmarket.stockallocation;

import com.example.freshmarket.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

// F11 FEFO 차감 이력: 취소/반품 시 역추적해서 원래 로트로 복원(F16, F17)하기 위해 필요
@Entity
@Table(name = "stock_allocation")
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AttributeOverride(name = "id", column = @Column(name = "allocation_id"))
public class StockAllocation extends BaseEntity {

    @Column(name = "order_item_id", nullable = false)
    private Long orderItemId;

    @Column(name = "lot_id", nullable = false)
    private Long lotId;

    @Column(nullable = false)
    private int qty;

    @Column(name = "allocated_at", nullable = false)
    private LocalDateTime allocatedAt = LocalDateTime.now();

    @Builder
    private StockAllocation(Long orderItemId, Long lotId, int qty, LocalDateTime allocatedAt) {
        this.orderItemId = orderItemId;
        this.lotId = lotId;
        this.qty = qty;
        this.allocatedAt = allocatedAt != null ? allocatedAt : LocalDateTime.now();
    }
}
