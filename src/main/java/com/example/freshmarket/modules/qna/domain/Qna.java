package com.example.freshmarket.modules.qna.domain;

import com.example.freshmarket.common.entity.BaseMutableTimeEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Table(name = "qna")
@AttributeOverride(name = "id", column = @Column(name = "qna_id"))
@Entity
@Getter
@ToString(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Qna extends BaseMutableTimeEntity {

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @ToString.Include
    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "question", nullable = false, columnDefinition = "TEXT")
    private String question;

    @Column(name = "answer", columnDefinition = "TEXT")
    private String answer;

    @Column(name = "answered_by")
    private Long answeredBy;

    @Column(name = "is_public", nullable = false)
    private Boolean isPublic;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private QnaStatus status;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public void update(String title, String question, Boolean isPublic) {
        this.title = title;
        this.question = question;
        this.isPublic = isPublic;
    }

    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
    }
}