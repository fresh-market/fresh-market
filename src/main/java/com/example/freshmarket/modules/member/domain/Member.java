package com.example.freshmarket.modules.member.domain;

import com.example.freshmarket.common.entity.BaseMutableTimeEntity;
import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

    @Column(name = "member_grade_id", nullable = false)
    private Long memberGradeId;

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
            Long memberGradeId, boolean marketingAgreed) {
        this.email = Objects.requireNonNull(email, "email");
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash");
        this.name = Objects.requireNonNull(name, "name");
        this.phone = Objects.requireNonNull(phone, "phone");
        this.memberGradeId = Objects.requireNonNull(memberGradeId, "memberGradeId");
        this.marketingAgreed = marketingAgreed;
        this.status = MemberStatus.ACTIVE;
    }

    // Todo: admin 도메인(F27/F30) 필요로 임시 추가. member 담당 팀원과 최종 검토 필요.
    // 탈퇴(WITHDRAWN)는 종단 상태이므로, 탈퇴 후에는 다른 상태 전이를 막는다.
    public void block() {
        ensureNotWithdrawn();

        if (this.status == MemberStatus.BLOCKED) {
            throw new BusinessException(ErrorCode.ALREADY_BLOCKED_MEMBER);
        }

        this.status = MemberStatus.BLOCKED;
    }

    public void reactivate() {
        ensureNotWithdrawn();

        if (this.status == MemberStatus.ACTIVE) {
            throw new BusinessException(ErrorCode.ALREADY_ACTIVE_MEMBER);
        }

        this.status = MemberStatus.ACTIVE;
    }

    public void changeGrade(Long memberGradeId) {
        ensureNotWithdrawn();
        this.memberGradeId = Objects.requireNonNull(memberGradeId, "memberGradeId는 null일 수 없습니다.");
    }

    private void ensureNotWithdrawn() {
        if (this.status == MemberStatus.WITHDRAWN) {
            throw new BusinessException(ErrorCode.WITHDRAWN_MEMBER);
        }
    }
}
