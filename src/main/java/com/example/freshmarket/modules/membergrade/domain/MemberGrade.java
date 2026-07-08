package com.example.freshmarket.modules.membergrade.domain;

import com.example.freshmarket.common.entity.BaseMutableTimeEntity;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Objects;

@Getter
@Entity
@Table(name = "member_grade")
@AttributeOverride(name = "id", column = @Column(name = "member_grade_id"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MemberGrade extends BaseMutableTimeEntity {

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(name = "discount_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal discountRate;

    @Column(name = "promotion_rule")
    private String promotionRule;

    @Column(name = "is_default", nullable = false)
    private boolean isDefault;

    @Builder
    private MemberGrade(String name, BigDecimal discountRate, String promotionRule, boolean isDefault) {
        this.name = Objects.requireNonNull(name, "name");
        this.discountRate = Objects.requireNonNull(discountRate, "discountRate");
        this.promotionRule = promotionRule;
        this.isDefault = isDefault;
    }
}
