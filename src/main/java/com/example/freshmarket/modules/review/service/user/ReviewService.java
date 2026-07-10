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

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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

        if (!order.getMemberId().equals(memberId)) {
            throw new BusinessException(ErrorCode.ORDER_ITEM_NOT_OWNED);
        }

        if (reviewRepository.existsByOrderItemId(request.getOrderItemId())) {
            throw new BusinessException(ErrorCode.REVIEW_ALREADY_EXISTS);
        }

        Review review = Review.builder()
                .productId(product.getId())
                .memberId(member.getId())
                .orderItemId(orderItem.getId())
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
                .findAllByProductIdAndIsPublicTrueAndDeletedAtIsNull(productId, pageable);
        return ReviewListResponse.of(reviewPage, resolveMemberNicknames(reviewPage));
    }

    // 내가 작성한 리뷰 목록 조회 (마이페이지)
    public ReviewListResponse getMyReviews(Long memberId, Pageable pageable) {
        Page<Review> reviewPage = reviewRepository
                .findAllByMemberIdAndDeletedAtIsNull(memberId, pageable);
        return ReviewListResponse.of(reviewPage, resolveMemberNicknames(reviewPage));
    }

    // 리뷰 상세 조회
    public ReviewDetailResponse getReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .filter(r -> r.getDeletedAt() == null)
                .orElseThrow(() -> new BusinessException(ErrorCode.REVIEW_NOT_FOUND));

        Product product = productRepository.findById(review.getProductId())
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
        Member member = memberRepository.findById(review.getMemberId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        return ReviewDetailResponse.of(review, product.getName(), member.getName());
    }

    // 리뷰 수정 (본인 리뷰만 가능)
    @Transactional
    public ReviewDetailResponse updateReview(Long memberId, Long reviewId, ReviewUpdateRequest request) {
        Review review = reviewRepository.findByIdAndMemberIdAndDeletedAtIsNull(reviewId, memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.REVIEW_ACCESS_DENIED));

        review.update(request.getRating(), request.getTitle(), request.getContent());

        Product product = productRepository.findById(review.getProductId())
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
        Member member = memberRepository.findById(review.getMemberId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        return ReviewDetailResponse.of(review, product.getName(), member.getName());
    }

    // 리뷰 삭제 (soft delete, 본인 리뷰만 가능)
    @Transactional
    public void deleteReview(Long memberId, Long reviewId) {
        Review review = reviewRepository.findByIdAndMemberIdAndDeletedAtIsNull(reviewId, memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.REVIEW_ACCESS_DENIED));

        review.softDelete();
    }

    private Map<Long, String> resolveMemberNicknames(Page<Review> reviewPage) {
        List<Long> memberIds = reviewPage.getContent().stream()
                .map(Review::getMemberId)
                .distinct()
                .toList();

        return memberRepository.findAllById(memberIds).stream()
                .collect(Collectors.toMap(Member::getId, Member::getName));
    }
}