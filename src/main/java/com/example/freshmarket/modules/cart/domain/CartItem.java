package com.example.freshmarket.modules.cart.domain;

import com.example.freshmarket.common.entity.BaseMutableTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "cart_item")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AttributeOverride(name = "id", column = @Column(name = "cart_item_id"))
public class CartItem extends BaseMutableTimeEntity {

    @Column(name = "cart_id", nullable = false)
    private Long cartId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(nullable = false)
    private int qty = 1;

    @Builder
    private CartItem(Long cartId, Long productId, int qty) {
        this.cartId = cartId;
        this.productId = productId;
        this.qty = qty;
    }
}
