package com.example.freshmarket.modules.user_product.qna.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class QnaListResponse {
    private Long id;
    private Long productId;
    private String title;
    private Boolean isPublic;
    private String status;
    private LocalDateTime createdAt;
    private Boolean isSecret;
}