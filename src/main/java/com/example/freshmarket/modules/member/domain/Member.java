package com.example.freshmarket.modules.member.domain;

import com.example.freshmarket.common.entity.BaseMutableTimeEntity;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;
import java.util.Objects;

// Todo: 회원 담당 팀원의 실제 엔티티가 아직 이 브랜치에 없어 order F11 개발을 위해 만든 버전입니다.
// 담당 팀원 엔티티(feature/member-api)가 나오면 이 파일과 합치거나 교체해주세요. (V1__init_schema.sql member 테이블 기준)
// V1에는 옛 ddl.sql에 있던 nickname 컬럼이 없어져서 제거했다.
@Entity
@Table(
    name = "member",
    uniqueConstraints = @UniqueConstraint(name = "uk_member_email", columnNames = "email")
)
@AttributeOverride(name = "id", column = @Column(name = "member_id"))
public class Member extends BaseMutableTimeEntity {

    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    // 등급은 연관관계 매핑 대신 FK 컬럼을 그대로 필드로 반영한다 (jpa-rdb-guideline 2장)
    @Column(name = "member_grade_id", nullable = false)
    private Long memberGradeId;

    @Column(name = "is_marketing_agreed", nullable = false)
    private boolean marketingAgreed;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private MemberStatus status;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    protected Member() {
        // JPA가 프록시, 리플렉션으로 사용하는 기본 생성자. 외부에서 직접 호출하지 않는다.
    }

    private Member(String email, String passwordHash, String name, String phone,
                    Long memberGradeId, boolean marketingAgreed) {
        this.email = requireNonBlank(email, "email");
        this.passwordHash = requireNonBlank(passwordHash, "passwordHash");
        this.name = requireNonBlank(name, "name");
        this.phone = requireNonBlank(phone, "phone");
        this.memberGradeId = Objects.requireNonNull(memberGradeId, "memberGradeId는 null일 수 없습니다.");
        this.marketingAgreed = marketingAgreed;
        this.status = MemberStatus.ACTIVE;
    }

    // 이름 있는 정적 팩터리로 "회원가입"이라는 의도를 드러낸다 (effective-java 아이템 1)
    public static Member register(String email, String passwordHash, String name,
                                   String phone, Long memberGradeId, boolean marketingAgreed) {
        return new Member(email, passwordHash, name, phone, memberGradeId, marketingAgreed);
    }

    // Setter 대신 상태 전이 의도를 드러내는 도메인 메서드로 노출한다 (F3 회원 탈퇴, 소프트딜리트)
    public void withdraw() {
        this.status = MemberStatus.WITHDRAWN;
        this.deletedAt = LocalDateTime.now();
    }

    public void block() {
        ensureNotWithdrawn();
        this.status = MemberStatus.BLOCKED;
    }

    public void reactivate() {
        ensureNotWithdrawn();
        this.status = MemberStatus.ACTIVE;
    }

    public void changePhone(String phone) {
        ensureNotWithdrawn();
        this.phone = requireNonBlank(phone, "phone");
    }

    public void changeGrade(Long memberGradeId) {
        ensureNotWithdrawn();
        this.memberGradeId = Objects.requireNonNull(memberGradeId, "memberGradeId는 null일 수 없습니다.");
    }

    // 탈퇴(소프트딜리트)는 종단 상태이므로, 탈퇴 후에는 다른 상태 전이를 막는다 (F3)
    private void ensureNotWithdrawn() {
        if (this.status == MemberStatus.WITHDRAWN) {
            throw new IllegalStateException("탈퇴한 회원의 상태는 변경할 수 없습니다.");
        }
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + "는 비어 있을 수 없습니다.");
        }
        return value;
    }

    public boolean isWithdrawn() {
        return this.status == MemberStatus.WITHDRAWN;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public Long getMemberGradeId() {
        return memberGradeId;
    }

    public boolean isMarketingAgreed() {
        return marketingAgreed;
    }

    public MemberStatus getStatus() {
        return status;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    @Override
    public String toString() {
        // passwordHash는 민감정보이므로 toString에 넣지 않는다 (로그 유출 방지)
        return "Member{" +
                "id=" + getId() +
                ", email='" + email + '\'' +
                ", status=" + status +
                '}';
    }
}
