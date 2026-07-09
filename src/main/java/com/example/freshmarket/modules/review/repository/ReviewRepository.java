package com.example.freshmarket.modules.review.repository;

import com.example.freshmarket.modules.review.domain.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    // 상품별 공개 리뷰 목록 조회(삭제 제외)
    Page<Review> findAllByProduct_IdAndIsPublicTrueAndDeletedAtIsNull(Long productId, Pageable pageable);

    // 본인이 작성한 리뷰 목록 조회 (마이페이지용)
    Page<Review> findAllByMember_IdAndDeletedAtIsNull(Long memberId, Pageable pageable);

    // 본인이 작성한 리뷰인지 확인 (수정/삭제 권한 검증용)
    Optional<Review> findByIdAndMember_IdAndDeletedAtIsNull(Long reviewId, Long memberId);

    // 구매 건당 1회 작성 제약 검증용
    boolean existsByOrderItem_Id(Long orderItemId);

    // 리뷰 상세 조회 (상품, 회원, 주문상품 함께 조회)
    @EntityGraph(attributePaths = {"product", "member", "orderItem"})
    @Override
    Optional<Review> findById(Long id);
}
