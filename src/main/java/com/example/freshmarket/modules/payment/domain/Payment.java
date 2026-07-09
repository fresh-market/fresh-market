package com.example.freshmarket.modules.payment.domain;

import com.example.freshmarket.common.entity.BaseMutableTimeEntity;
import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "payment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AttributeOverride(name = "id", column = @Column(name = "payment_id"))
public class Payment extends BaseMutableTimeEntity {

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
    // V1__init_schema.sql 컬럼명은 payment_due_at이 아니라 payment_due_dt
    @Column(name = "payment_due_dt")
    private LocalDateTime paymentDueDt;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @Builder
    private Payment(Long orderId, PaymentMethod method, int amount, PaymentStatus status,
                     LocalDateTime paymentDueDt) {
        this.orderId = orderId;
        this.method = method;
        this.amount = amount;
        this.status = status != null ? status : PaymentStatus.PENDING;
        this.paymentDueDt = paymentDueDt;
    }

    public void cancel() {
        if (this.status != PaymentStatus.PENDING) {
            throw new BusinessException(ErrorCode.PAYMENT_NOT_PENDING);
        }
        this.status = PaymentStatus.CANCELED;
    }
}
