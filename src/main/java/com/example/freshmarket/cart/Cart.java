package com.example.freshmarket.cart;

import com.example.freshmarket.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

// Todo: 장바구니 담당 팀원 개발 위해 order F11 개발용으로 임시 생성한 엔티티입니다.
// merge할 때 실제 Cart 엔티티로 합치거나 교체해주세요. (V1__init_schema.sql cart 테이블 기준)
@Entity
@Table(name = "cart")
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AttributeOverride(name = "id", column = @Column(name = "cart_id"))
public class Cart extends BaseEntity {

    @Column(name = "member_id", nullable = false, unique = true)
    private Long memberId;

    @Builder
    private Cart(Long memberId) {
        this.memberId = memberId;
    }
}
