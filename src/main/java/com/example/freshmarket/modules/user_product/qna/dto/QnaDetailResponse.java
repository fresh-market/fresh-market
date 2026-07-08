package com.example.freshmarket.modules.user_product.qna.dto;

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
}