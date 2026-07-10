package com.example.freshmarket.modules.orderstatushistory.domain;

import com.example.freshmarket.common.entity.BaseImmutableTimeEntity;
import com.example.freshmarket.modules.order.domain.OrderStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

// V1__init_schema.sql 기준: changed_by/changed_at 컬럼이 없어짐(누가/언제 바꿨는지는 상위 BaseImmutableTimeEntity의
// created_at으로 대체). 이력성 테이블이라 수정되지 않으므로 BaseImmutableTimeEntity를 상속한다.
@Entity
@Table(name = "order_status_history")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AttributeOverride(name = "id", column = @Column(name = "order_status_history_id"))
public class OrderStatusHistory extends BaseImmutableTimeEntity {

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    // 최초 생성(PAYMENT_PENDING 진입)은 from이 없어 null 허용
    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", length = 30)
    private OrderStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false, length = 30)
    private OrderStatus toStatus;

    @Builder
    private OrderStatusHistory(Long orderId, OrderStatus fromStatus, OrderStatus toStatus) {
        this.orderId = orderId;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
    }
}
