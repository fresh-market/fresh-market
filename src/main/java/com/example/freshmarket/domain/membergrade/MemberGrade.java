package com.example.freshmarket.domain.membergrade;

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

    // 회원가입 시 신규 회원에게 부여되는 기본 등급명. member_grade 테이블에 시드로 존재해야 한다.
    public static final String DEFAULT_GRADE_NAME = "기본";

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(name = "discount_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal discountRate;

    @Column(name = "promotion_rule")
    private String promotionRule;

    @Builder
    private MemberGrade(String name, BigDecimal discountRate, String promotionRule) {
        this.name = Objects.requireNonNull(name, "name");
        this.discountRate = Objects.requireNonNull(discountRate, "discountRate");
        this.promotionRule = promotionRule;
    }
}
