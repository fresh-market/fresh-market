package com.example.freshmarket.domain.cart;

import com.example.freshmarket.common.entity.BaseMutableTimeEntity;
import com.example.freshmarket.domain.member.Member;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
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

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false, unique = true)
    private Member member;

    // F1 회원가입: 1인 1카트 생성
    @Builder
    private Cart(Member member) {
        this.member = Objects.requireNonNull(member, "member");
    }
}
