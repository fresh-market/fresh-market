package com.example.freshmarket.user_product.review.domain;

import com.example.freshmarket.common.entity.BaseEntity;
import com.example.freshmarket.member.Member;
import com.example.freshmarket.user_product.product.domain.Product;
import jakarta.persistence.*;
import lombok.*;

@Table(name = "qna")
@AttributeOverride(name = "id", column = @Column(name = "qna_id"))
@Entity
@Getter
@ToString(onlyExplicitlyIncluded = true) // @ToString.Include가 붙은 컬럼만 출력하도록 설정
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Qna  extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(nullable = false, length = 255)
    private String title;


}
