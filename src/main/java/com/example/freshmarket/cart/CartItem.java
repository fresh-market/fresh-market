package com.example.freshmarket.cart;

import com.example.freshmarket.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

// Todo: 장바구니 담당 팀원 개발 위해 order F11 개발용으로 임시 생성한 엔티티입니다.
// merge할 때 실제 CartItem 엔티티로 합치거나 교체해주세요. (V1__init_schema.sql cart_item 테이블 기준)
@Entity
@Table(name = "cart_item")
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AttributeOverride(name = "id", column = @Column(name = "cart_item_id"))
public class CartItem extends BaseEntity {

    @Column(name = "cart_id", nullable = false)
    private Long cartId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(nullable = false)
    private int qty = 1;

    @Column(name = "added_at", nullable = false)
    private LocalDateTime addedAt = LocalDateTime.now();

    @Builder
    private CartItem(Long cartId, Long productId, int qty, LocalDateTime addedAt) {
        this.cartId = cartId;
        this.productId = productId;
        this.qty = qty;
        this.addedAt = addedAt != null ? addedAt : LocalDateTime.now();
    }
}
