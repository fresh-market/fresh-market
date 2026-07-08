package com.example.freshmarket.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;

import java.time.LocalDateTime;

// 이력성 테이블용 공통 상위 엔티티
// INSERT 후 수정되지 않는 테이블에 상속
@Getter
@MappedSuperclass
public abstract class BaseImmutableTimeEntity extends BaseEntity {

    // 행 생성 시각: 최초 저장 시 한 번만 기록되고 이후 갱신되지 않는다.
    @Column(name = "created_at", insertable = false, updatable = false, nullable = false)
    private LocalDateTime createdAt;
}
