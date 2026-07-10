package com.example.freshmarket.modules.qna.repository;

import com.example.freshmarket.modules.qna.domain.Qna;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface QnaRepository extends JpaRepository<Qna, Long> {

    // 상품별 QnA 목록 조회
    Page<Qna> findAllByProductIdAndDeletedAtIsNull(Long productId, Pageable pageable);

    // 본인이 작성한 QnA 조회 (수정/삭제 권한 확인용)
    Optional<Qna> findByIdAndMemberIdAndDeletedAtIsNull(Long qnaId, Long memberId);

}