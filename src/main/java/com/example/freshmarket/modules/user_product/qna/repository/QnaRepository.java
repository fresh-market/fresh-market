package com.example.freshmarket.modules.user_product.qna.repository;

import com.example.freshmarket.modules.user_product.qna.domain.Qna;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface QnaRepository extends JpaRepository<Qna, Long> {

    // 상품별 QnA 목록 조회
    Page<Qna> findAllByProduct_IdAndDeletedAtIsNull(Long productId, Pageable pageable);

    // 본인이 작성한 QnA 조회 (수정/삭제 권한 확인용)
    Optional<Qna> findByIdAndMember_IdAndDeletedAtIsNull(Long qnaId, Long memberId);

    // QnA 상세 조회 (상품, 회원, 답변자 함께 조회)
    @EntityGraph(attributePaths = {"product", "member", "answeredBy"})
    @Override
    Optional<Qna> findById(Long id);
}