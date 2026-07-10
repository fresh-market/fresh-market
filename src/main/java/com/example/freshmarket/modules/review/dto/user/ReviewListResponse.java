package com.example.freshmarket.modules.review.dto.user;

import com.example.freshmarket.modules.review.domain.Review;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Getter
@Builder
public class ReviewListResponse {
    private List<ReviewSummary> reviews;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;

    public static ReviewListResponse of(Page<Review> reviewPage, Map<Long, String> memberNicknames) {
        List<ReviewSummary> summaries = reviewPage.getContent().stream()
                .map(review -> ReviewSummary.of(review, memberNicknames.get(review.getMemberId())))
                .toList();

        return ReviewListResponse.builder()
                .reviews(summaries)
                .page(reviewPage.getNumber())
                .size(reviewPage.getSize())
                .totalElements(reviewPage.getTotalElements())
                .totalPages(reviewPage.getTotalPages())
                .build();
    }

    // 리뷰 목록 화면에서 각 리뷰 한 건만 보여주는 용도
    @Getter
    @Builder
    public static class ReviewSummary {
        private Long id;
        private String memberNickname;
        private Integer rating;
        private String title;
        private String content;
        private LocalDateTime createdAt;

        public static ReviewSummary of(Review review, String memberNickname) {
            return ReviewSummary.builder()
                    .id(review.getId())
                    .memberNickname(memberNickname)
                    .rating(review.getRating())
                    .title(review.getTitle())
                    .content(review.getContent())
                    .createdAt(review.getCreatedAt())
                    .build();
        }
    }
}