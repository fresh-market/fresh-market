package com.example.freshmarket.modules.cart.domain;

import com.example.freshmarket.common.entity.BaseMutableTimeEntity;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Objects;

@Getter
@Entity
@Table(name = "cart")
@AttributeOverride(name = "id", column = @Column(name = "cart_id"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Cart extends BaseMutableTimeEntity {

    @Column(name = "member_id", nullable = false, unique = true)
    private Long memberId;

    // F1 회원가입: 1인 1카트 생성
    @Builder
    private Cart(Long memberId) {
        this.memberId = Objects.requireNonNull(memberId, "memberId");
    }
}
