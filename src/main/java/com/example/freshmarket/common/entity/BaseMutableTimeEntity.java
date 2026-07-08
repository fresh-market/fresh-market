package com.example.freshmarket.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;

import java.time.LocalDateTime;

// 수정되는 테이블용 공통 엔티티(이력성 외의 테이블: 대부분의 테이블)
// INSERT 후 UPDATE 되는 테이블 상속
@Getter
@MappedSuperclass
public abstract class BaseMutableTimeEntity extends BaseEntity {

    // 행 생성 시각: 최초 저장 시 한 번만 기록되고 이후 갱신되지 않는다.
    @Column(name = "created_at", insertable = false, updatable = false, nullable = false)
    private LocalDateTime createdAt;

    // 행 수정 시각: 저장, 수정 시마다 갱신된다.
    @Column(name = "updated_at", insertable = false, updatable = false, nullable = false)
    private LocalDateTime updatedAt;
}
