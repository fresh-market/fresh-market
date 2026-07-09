package com.example.freshmarket.modules.qna.dto.user;

import com.example.freshmarket.modules.qna.domain.Qna;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class QnaDetailResponse {
    private Long id;
    private Long productId;
    private Long memberId;
    private String title;
    private String question;
    private String answer;
    private Long answeredBy;
    private Boolean isPublic;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static QnaDetailResponse from(Qna qna) {
        return QnaDetailResponse.builder()
                .id(qna.getId())
                .productId(qna.getProduct().getId())
                .memberId(qna.getMember().getId())
                .title(qna.getTitle())
                .question(qna.getQuestion())
                .answer(qna.getAnswer())
                .answeredBy(qna.getAnsweredBy() != null ? qna.getAnsweredBy().getId() : null)
                .isPublic(qna.getIsPublic())
                .status(qna.getStatus().name())
                .createdAt(qna.getCreatedAt())
                .updatedAt(qna.getUpdatedAt())
                .build();
    }
}