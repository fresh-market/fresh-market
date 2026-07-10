package com.example.freshmarket.modules.payment.repository;

import com.example.freshmarket.modules.payment.domain.Payment;
import com.example.freshmarket.modules.payment.domain.QPayment;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

@RequiredArgsConstructor
public class PaymentCustomRepositoryImpl implements PaymentCustomRepository {

    private final JPAQueryFactory queryFactory;

    @Override
    public Optional<Payment> findByOrderIdForUpdate(Long orderId) {

        QPayment payment = QPayment.payment;

        return Optional.ofNullable(
                queryFactory.selectFrom(payment)
                        .where(payment.orderId.eq(orderId))
                        .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                        .fetchOne()
        );
    }
}
