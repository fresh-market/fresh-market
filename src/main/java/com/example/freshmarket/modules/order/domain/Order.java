package com.example.freshmarket.modules.order.domain;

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
@Table(name = "orders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AttributeOverride(name = "id", column = @Column(name = "order_id"))
public class Order extends BaseMutableTimeEntity {

    @Column(name = "order_no", nullable = false, length = 30)
    private String orderNo;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrderStatus status = OrderStatus.PAYMENT_PENDING;

    @Column(name = "product_amount", nullable = false)
    private int productAmount;

    @Column(name = "discount_amount", nullable = false)
    private int discountAmount;

    @Column(name = "shipping_fee", nullable = false)
    private int shippingFee;

    @Column(name = "total_amount", nullable = false)
    private int totalAmount;

    @Column(name = "earned_point", nullable = false)
    private int earnedPoint = 0;

    // 배송지 스냅샷 (address 테이블 실시간 참조 대신 주문 시점 값 보존)
    @Column(name = "ship_recipient", nullable = false, length = 50)
    private String shipRecipient;

    @Column(name = "ship_phone", nullable = false, length = 20)
    private String shipPhone;

    @Column(name = "ship_zipcode", nullable = false, length = 10)
    private String shipZipcode;

    @Column(name = "ship_address", nullable = false, length = 500)
    private String shipAddress;

    @Column(name = "ship_message", length = 255)
    private String shipMessage;

    @Column(name = "ordered_at", nullable = false)
    private LocalDateTime orderedAt = LocalDateTime.now();

    @Builder
    private Order(String orderNo, Long memberId, OrderStatus status, int productAmount,
                  int discountAmount, int shippingFee, int totalAmount, int earnedPoint,
                  String shipRecipient, String shipPhone, String shipZipcode,
                  String shipAddress, String shipMessage, LocalDateTime orderedAt) {
        this.orderNo = orderNo;
        this.memberId = memberId;
        this.status = status != null ? status : OrderStatus.PAYMENT_PENDING;
        this.productAmount = productAmount;
        this.discountAmount = discountAmount;
        this.shippingFee = shippingFee;
        this.totalAmount = totalAmount;
        this.earnedPoint = earnedPoint;
        this.shipRecipient = shipRecipient;
        this.shipPhone = shipPhone;
        this.shipZipcode = shipZipcode;
        this.shipAddress = shipAddress;
        this.shipMessage = shipMessage;
        this.orderedAt = orderedAt != null ? orderedAt : LocalDateTime.now();
    }

    // order_id를 사용해 OrderNo 할당
    public void assignOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public void cancel() {
        if (this.status != OrderStatus.PAYMENT_PENDING) {
            throw new BusinessException(ErrorCode.PAYMENT_NOT_PENDING);
        }

        this.status = OrderStatus.CANCELED;
    }
}
