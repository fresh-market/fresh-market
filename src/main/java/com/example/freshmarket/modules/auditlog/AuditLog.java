package com.example.freshmarket.modules.auditlog;

import com.example.freshmarket.common.entity.BaseImmutableTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// V1__init_schema.sql 기준: audit_log는 created_at만 있고 updated_at은 없음 -> BaseImmutableTimeEntity 상속.
// 더 이상 @CreatedDate/@EntityListeners(AuditingEntityListener.class)를 쓰지 않는다 (BaseImmutableTimeEntity가 DB default로 처리).
@Entity
@Table(name = "audit_log")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AttributeOverride(name = "id", column = @Column(name = "audit_log_id"))
public class AuditLog extends BaseImmutableTimeEntity {

    @Column(name = "admin_id", nullable = false)
    private Long adminId;

    @Column(nullable = false, length = 50)
    private String action;

    @Column(length = 100)
    private String target;

    // DDL(V1__init_schema.sql)에서 detail 컬럼이 TEXT로 정의되어 있어,
    // @Lob(LONGTEXT로 검증) 대신 컬럼 타입을 명시해 DDL과 일치시킴
    @Column(columnDefinition = "TEXT")
    private String detail;

    // AuditLog는 Service의 개념이 아니라 정적 팩토리 메서드로 만들었음
    private AuditLog(Long adminId, String action, String target, String detail) {
        this.adminId = adminId;
        this.action = action;
        this.target = target;
        this.detail = detail;
    }

    public static AuditLog create(Long adminId, String action, String target, String detail) {
        return new AuditLog(adminId, action, target, detail);
    }
}
