package com.example.freshmarket.domain.member;

import com.example.freshmarket.common.entity.BaseMutableTimeEntity;
import com.example.freshmarket.domain.membergrade.MemberGrade;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Entity
@Table(name = "member")
@AttributeOverride(name = "id", column = @Column(name = "member_id"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Member extends BaseMutableTimeEntity {

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false, length = 20)
    private String phone;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_grade_id", nullable = false)
    private MemberGrade memberGrade;

    @Column(name = "is_marketing_agreed", nullable = false)
    private boolean marketingAgreed;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MemberStatus status;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    // 신규 회원은 항상 ACTIVE 상태로, 탈퇴 이력 없이 생성된다.
    // status는 빌더 파라미터로 받지 않고 여기서 고정해, 외부에서 다른 상태로 생성하는 경로 자체를 차단한다.
    @Builder
    private Member(String email, String passwordHash, String name, String phone,
            MemberGrade memberGrade, boolean marketingAgreed) {
        this.email = Objects.requireNonNull(email, "email");
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash");
        this.name = Objects.requireNonNull(name, "name");
        this.phone = Objects.requireNonNull(phone, "phone");
        this.memberGrade = Objects.requireNonNull(memberGrade, "memberGrade");
        this.marketingAgreed = marketingAgreed;
        this.status = MemberStatus.ACTIVE;
    }
}
