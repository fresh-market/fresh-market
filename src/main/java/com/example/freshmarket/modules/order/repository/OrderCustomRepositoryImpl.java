package com.example.freshmarket.modules.order.repository;

import com.example.freshmarket.modules.order.domain.Order;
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
import java.util.Optional;

@RequiredArgsConstructor
public class OrderCustomRepositoryImpl implements OrderCustomRepository {

    private final JPAQueryFactory queryFactory;

    @Override
    public List<Long> findExpiredPendingOrderIds() {

        QOrder order = QOrder.order;
        QPayment payment = QPayment.payment;

        return queryFactory.select(order.id)
                .from(order)
                .join(payment).on(order.id.eq(payment.orderId))
                .where( payment.paymentDueDt.lt(LocalDateTime.now()),
                        order.status.eq(OrderStatus.PAYMENT_PENDING),
                        payment.status.eq(PaymentStatus.PENDING))
                .fetch();
    }

    @Override
    public Optional<Order> findByIdForUpdate(Long orderId) {

        QOrder order = QOrder.order;

        return Optional.ofNullable(
                queryFactory.selectFrom(order)
                        .where(order.id.eq(orderId))
                        .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                        .fetchOne()
        );
    }
}
