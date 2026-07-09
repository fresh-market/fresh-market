package com.example.freshmarket.modules.review.controller.user;

import com.example.freshmarket.common.response.SuccessResponse;
import com.example.freshmarket.modules.review.dto.user.*;
import com.example.freshmarket.modules.review.service.user.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    //리뷰 작성
    @PostMapping
    public ResponseEntity<SuccessResponse<ReviewCreateResponse>> createReview(
            @RequestAttribute("memberId") Long memberId,
            @Valid @RequestBody ReviewCreateRequest request
    ) {
        ReviewCreateResponse response = reviewService.createReview(memberId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(SuccessResponse.of(response));
    }

    // 상품별 리뷰 목록 조회
    @GetMapping("/products/{productId}")
    public ResponseEntity<SuccessResponse<ReviewListResponse>> getReviewsByProduct (
            @PathVariable Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        ReviewListResponse response = reviewService.getReviewsByProduct(productId, pageable);

        return ResponseEntity.ok(SuccessResponse.of(response));
    }

    // 내가 작성한 리뷰 목록 조회 (마이페이지)
    @GetMapping("/me")
    public ResponseEntity<SuccessResponse<ReviewListResponse>> getMyReviews(
            @RequestAttribute("memberId") Long memberId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        ReviewListResponse response = reviewService.getMyReviews(memberId, pageable);
        return ResponseEntity.ok(SuccessResponse.of(response));
    }

    // 리뷰 상세 조회
    @GetMapping("/{reviewId}")
    public ResponseEntity<SuccessResponse<ReviewDetailResponse>> getReview (
            @PathVariable Long reviewId
    ) {
        ReviewDetailResponse response = reviewService.getReview(reviewId);
        return ResponseEntity.ok(SuccessResponse.of(response));
    }

    // 리뷰 수정
    @PatchMapping("/{reviewId}")
    public ResponseEntity<SuccessResponse<ReviewDetailResponse>> updateReview (
            @RequestAttribute("memberId") Long memberId,
            @PathVariable Long reviewId,
            @Valid @RequestBody ReviewUpdateRequest request
    ) {
        ReviewDetailResponse response = reviewService.updateReview(memberId, reviewId, request);
        return ResponseEntity.ok(SuccessResponse.of(response));
    }

    // 리뷰 삭제
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Void> deleteReview (
            @RequestAttribute("memberId") Long memberId,
            @PathVariable Long reviewId
    ) {
        reviewService.deleteReview(memberId, reviewId);
        return ResponseEntity.noContent().build();
    }
}
