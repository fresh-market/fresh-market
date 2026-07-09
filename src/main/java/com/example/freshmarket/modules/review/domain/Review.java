package com.example.freshmarket.modules.review.domain;

import com.example.freshmarket.common.entity.BaseMutableTimeEntity;
import com.example.freshmarket.modules.member.domain.Member;
import com.example.freshmarket.modules.orderitem.domain.OrderItem;
import com.example.freshmarket.modules.product.domain.Product;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Table(name = "review")
@AttributeOverride(name = "id", column = @Column(name = "review_id"))
@Entity
@Getter
@ToString(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Review extends BaseMutableTimeEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    // 구매 건당 1회 리뷰 제약을 표현하는 연관관계
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_item_id", nullable = false, unique = true)
    private OrderItem orderItem;

    @Column(nullable = false)
    private Integer rating;

    @ToString.Include
    @Column(length = 255)
    private String title;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "is_public", nullable = false)
    private Boolean isPublic;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public void update(Integer rating, String title, String content) {
        this.rating = rating;
        this.title = title;
        this.content = content;
    }

    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
    }
}
