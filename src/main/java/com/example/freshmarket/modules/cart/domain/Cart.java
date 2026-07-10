package com.example.freshmarket.modules.cart.domain;

import com.example.freshmarket.common.entity.BaseMutableTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "cart")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AttributeOverride(name = "id", column = @Column(name = "cart_id"))
public class Cart extends BaseMutableTimeEntity {

    @Column(name = "member_id", nullable = false, unique = true)
    private Long memberId;

    @Builder
    private Cart(Long memberId) {
        this.memberId = memberId;
    }
}
