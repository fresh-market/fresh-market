package com.example.freshmarket.modules.review.dto.user;

import com.example.freshmarket.modules.review.domain.Review;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ReviewDetailResponse {
    private Long id;
    private Long productId;
    private String productName;
    private Long memberId;
    private String memberNickname;
    private Integer rating;
    private String title;
    private String content;
    private Boolean isPublic;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ReviewDetailResponse of(Review review, String productName, String memberNickname) {
        return ReviewDetailResponse.builder()
                .id(review.getId())
                .productId(review.getProductId())
                .productName(productName)
                .memberId(review.getMemberId())
                .memberNickname(memberNickname)
                .rating(review.getRating())
                .title(review.getTitle())
                .content(review.getContent())
                .isPublic(review.getIsPublic())
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();
    }
}