package com.example.freshmarket.modules.review.service.user;

import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import com.example.freshmarket.modules.member.domain.Member;
import com.example.freshmarket.modules.member.repository.MemberRepository;
import com.example.freshmarket.modules.order.domain.Order;
import com.example.freshmarket.modules.order.repository.OrderRepository;
import com.example.freshmarket.modules.orderitem.domain.OrderItem;
import com.example.freshmarket.modules.orderitem.repository.OrderItemRepository;
import com.example.freshmarket.modules.product.domain.Product;
import com.example.freshmarket.modules.product.repository.ProductRepository;
import com.example.freshmarket.modules.review.domain.Review;
import com.example.freshmarket.modules.review.dto.user.ReviewCreateRequest;
import com.example.freshmarket.modules.review.dto.user.ReviewCreateResponse;
import com.example.freshmarket.modules.review.dto.user.ReviewDetailResponse;
import com.example.freshmarket.modules.review.dto.user.ReviewListResponse;
import com.example.freshmarket.modules.review.dto.user.ReviewUpdateRequest;
import com.example.freshmarket.modules.review.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final MemberRepository memberRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;

    // 리뷰 작성
    @Transactional
    public ReviewCreateResponse createReview(Long memberId, ReviewCreateRequest request) {

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        OrderItem orderItem = orderItemRepository.findById(request.getOrderItemId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_ITEM_NOT_FOUND));

        Order order = orderRepository.findById(orderItem.getOrderId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_ITEM_NOT_FOUND));

        // 본인이 구매한 주문상품인지 검증 (다른 사람 주문으로 리뷰 작성 방지)
        if (!order.getMemberId().equals(memberId)) {
            throw new BusinessException(ErrorCode.ORDER_ITEM_NOT_OWNED);
        }

        // 이미 해당 주문상품에 리뷰가 존재하는지 검증 (구매 건당 1회)
        if (reviewRepository.existsByOrderItem_Id(request.getOrderItemId())) {
            throw new BusinessException(ErrorCode.REVIEW_ALREADY_EXISTS);
        }

        Review review = Review.builder()
                .product(product)
                .member(member)
                .orderItem(orderItem)
                .rating(request.getRating())
                .title(request.getTitle())
                .content(request.getContent())
                .isPublic(true)
                .build();

        Review saved = reviewRepository.save(review);
        return ReviewCreateResponse.from(saved);
    }

    // 상품별 리뷰 목록 조회 (공개, 미삭제)
    public ReviewListResponse getReviewsByProduct(Long productId, Pageable pageable) {
        Page<Review> reviewPage = reviewRepository
                .findAllByProduct_IdAndIsPublicTrueAndDeletedAtIsNull(productId, pageable);
        return ReviewListResponse.from(reviewPage);
    }

    // 내가 작성한 리뷰 목록 조회 (마이페이지)
    public ReviewListResponse getMyReviews(Long memberId, Pageable pageable) {
        Page<Review> reviewPage = reviewRepository
                .findAllByMember_IdAndDeletedAtIsNull(memberId, pageable);
        return ReviewListResponse.from(reviewPage);
    }

    // 리뷰 상세 조회
    public ReviewDetailResponse getReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .filter(r -> r.getDeletedAt() == null)
                .orElseThrow(() -> new BusinessException(ErrorCode.REVIEW_NOT_FOUND));
        return ReviewDetailResponse.from(review);
    }

    // 리뷰 수정 (본인 리뷰만 가능)
    @Transactional
    public ReviewDetailResponse updateReview(Long memberId, Long reviewId, ReviewUpdateRequest request) {
        Review review = reviewRepository.findByIdAndMember_IdAndDeletedAtIsNull(reviewId, memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.REVIEW_ACCESS_DENIED));

        review.update(request.getRating(), request.getTitle(), request.getContent());
        return ReviewDetailResponse.from(review);
    }

    // 리뷰 삭제 (soft delete, 본인 리뷰만 가능)
    @Transactional
    public void deleteReview(Long memberId, Long reviewId) {
        Review review = reviewRepository.findByIdAndMember_IdAndDeletedAtIsNull(reviewId, memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.REVIEW_ACCESS_DENIED));

        review.softDelete();
    }
}