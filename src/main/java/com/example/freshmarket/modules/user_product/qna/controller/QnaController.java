package com.example.freshmarket.modules.user_product.qna.controller;

import com.example.freshmarket.common.response.SuccessResponse;
import com.example.freshmarket.modules.user_product.qna.dto.QnaDetailResponse;
import com.example.freshmarket.modules.user_product.qna.dto.QnaListResponse;
import com.example.freshmarket.modules.user_product.qna.dto.QnaUpdateRequest;
import com.example.freshmarket.modules.user_product.qna.service.QnaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/user-product/{productId}/qna")
@RequiredArgsConstructor
public class QnaController {

    private final QnaService qnaService;

    // QnA 목록 조회
    @GetMapping
    public ResponseEntity<SuccessResponse<Page<QnaListResponse>>> getQnaList(
            @PathVariable Long productId,
            @RequestParam Long currentMemberId,
            @RequestParam(defaultValue = "false") boolean isAdmin,
            Pageable pageable
    ) {
        Page<QnaListResponse> result = qnaService.getQnaList(productId, currentMemberId, isAdmin, pageable);
        return ResponseEntity.ok(SuccessResponse.of(result));
    }

    // QnA 상세 조회
    @GetMapping("/{qnaId}")
    public ResponseEntity<SuccessResponse<QnaDetailResponse>> getQnaDetail(
            @PathVariable Long productId,
            @PathVariable Long qnaId,
            @RequestParam Long currentMemberId,
            @RequestParam(defaultValue = "false") boolean isAdmin
    ) {
        QnaDetailResponse result = qnaService.getQnaDetail(qnaId, currentMemberId, isAdmin);
        return ResponseEntity.ok(SuccessResponse.of(result));
    }

    // QnA 수정
    @PatchMapping("/{qnaId}")
    public ResponseEntity<SuccessResponse<QnaDetailResponse>> updateQna(
            @PathVariable Long productId,
            @PathVariable Long qnaId,
            @RequestParam Long currentMemberId,
            @Valid @RequestBody QnaUpdateRequest request
    ) {
        QnaDetailResponse result = qnaService.updateQna(qnaId, currentMemberId, request);
        return ResponseEntity.ok(SuccessResponse.of(result));
    }

    // QnA 삭제
    @DeleteMapping("/{qnaId}")
    public ResponseEntity<Void> deleteQna(
            @PathVariable Long productId,
            @PathVariable Long qnaId,
            @RequestParam Long currentMemberId
    ) {
        qnaService.deleteQna(qnaId, currentMemberId);
        return ResponseEntity.noContent().build();
    }
}