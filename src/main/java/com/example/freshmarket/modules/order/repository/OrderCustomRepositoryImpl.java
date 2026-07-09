package com.example.freshmarket.modules.order.repository;

import com.example.freshmarket.modules.order.domain.OrderStatus;
import com.example.freshmarket.modules.order.domain.QOrder;
import com.example.freshmarket.modules.payment.domain.Payment;
import com.example.freshmarket.modules.payment.domain.PaymentStatus;
import com.example.freshmarket.modules.payment.domain.QPayment;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
public class OrderCustomRepositoryImpl implements OrderCustomRepository {

    private final JPAQueryFactory queryFactory;

    @Override
    public List<Payment> findExpiredPendingPayments() {

        QPayment payment = QPayment.payment;
        QOrder order = QOrder.order;

        return queryFactory.selectFrom(payment)
                .join(order).on(order.id.eq(payment.orderId))
                .where( payment.paymentDueDt.lt(LocalDateTime.now()),
                        order.status.eq(OrderStatus.PAYMENT_PENDING),
                        payment.status.eq(PaymentStatus.PENDING))
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .fetch();
    }
}
