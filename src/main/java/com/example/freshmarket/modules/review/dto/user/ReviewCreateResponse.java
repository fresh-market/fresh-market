package com.example.freshmarket.modules.review.dto.user;

import com.example.freshmarket.modules.review.domain.Review;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class ReviewCreateResponse {
    private Long id;
    private LocalDateTime createdAt;

    public static ReviewCreateResponse from(Review review) {
        return ReviewCreateResponse.builder()
                .id(review.getId())
                .createdAt(review.getCreatedAt())
                .build();
    }
}
