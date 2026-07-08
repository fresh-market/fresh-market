package com.example.freshmarket.modules.orderitem.domain;

import com.example.freshmarket.common.entity.BaseMutableTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "order_item")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AttributeOverride(name = "id", column = @Column(name = "order_item_id"))
public class OrderItem extends BaseMutableTimeEntity {

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    // 주문 시점 상품명 스냅샷 (product 테이블 변경과 무관하게 보존)
    @Column(name = "name_snapshot", nullable = false, length = 255)
    private String nameSnapshot;

    @Column(name = "unit_price", nullable = false)
    private int unitPrice;

    @Column(nullable = false)
    private int qty;

    @Enumerated(EnumType.STRING)
    @Column(name = "item_status", nullable = false, length = 20)
    private OrderItemStatus itemStatus = OrderItemStatus.ORDERED;

    @Builder
    private OrderItem(Long orderId, Long productId, String nameSnapshot, int unitPrice,
                       int qty, OrderItemStatus itemStatus) {
        this.orderId = orderId;
        this.productId = productId;
        this.nameSnapshot = nameSnapshot;
        this.unitPrice = unitPrice;
        this.qty = qty;
        this.itemStatus = itemStatus != null ? itemStatus : OrderItemStatus.ORDERED;
    }
}
