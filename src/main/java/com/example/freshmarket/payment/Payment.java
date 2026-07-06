package com.example.freshmarket.payment;

import com.example.freshmarket.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "payment")
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AttributeOverride(name = "id", column = @Column(name = "payment_id"))
public class Payment extends BaseEntity {

    @Column(name = "order_id", nullable = false, unique = true)
    private Long orderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentMethod method;

    @Column(nullable = false)
    private int amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status = PaymentStatus.PENDING;

    // PG 거래번호, 중복 콜백 멱등 처리용 (F12에서 채워짐)
    @Column(name = "pg_tid", unique = true, length = 100)
    private String pgTid;

    // 무통장입금만 사용(주문+24h), 그 외 결제수단은 null
    @Column(name = "payment_due_at")
    private LocalDateTime paymentDueAt;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @Builder
    private Payment(Long orderId, PaymentMethod method, int amount, PaymentStatus status,
                     LocalDateTime paymentDueAt) {
        this.orderId = orderId;
        this.method = method;
        this.amount = amount;
        this.status = status != null ? status : PaymentStatus.PENDING;
        this.paymentDueAt = paymentDueAt;
    }
}
