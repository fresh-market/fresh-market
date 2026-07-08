package com.example.freshmarket.modules.qna.service.user;

import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import com.example.freshmarket.modules.qna.domain.Qna;
import com.example.freshmarket.modules.qna.domain.QnaStatus;
import com.example.freshmarket.modules.qna.dto.user.QnaDetailResponse;
import com.example.freshmarket.modules.qna.dto.user.QnaListResponse;
import com.example.freshmarket.modules.qna.dto.user.QnaUpdateRequest;
import com.example.freshmarket.modules.qna.repository.QnaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QnaService {

    private final QnaRepository qnaRepository;

    // 상품별 QnA 목록 조회 (관리자는 비공개 글도 그대로 노출, 회원은 작성자 본인이 아니면 마스킹 처리)
    public Page<QnaListResponse> getQnaList(Long productId, Long currentMemberId, boolean isAdmin, Pageable pageable) {
        Page<Qna> qnaPage = qnaRepository.findAllByProduct_IdAndDeletedAtIsNull(productId, pageable);
        return qnaPage.map(qna -> QnaListResponse.from(qna, currentMemberId, isAdmin));
    }

    // QnA 상세 조회 (관리자는 비공개 글도 열람 가능, 회원은 작성자 본인만 열람 가능)
    public QnaDetailResponse getQnaDetail(Long qnaId, Long currentMemberId, boolean isAdmin) {
        Qna qna = qnaRepository.findById(qnaId)
                .orElseThrow(() -> new BusinessException(ErrorCode.QNA_NOT_FOUND));

        if (qna.getDeletedAt() != null) {
            throw new BusinessException(ErrorCode.QNA_NOT_FOUND);
        }

        boolean isOwner = qna.getMember().getId().equals(currentMemberId);
        if (!isAdmin && !qna.getIsPublic() && !isOwner) {
            throw new BusinessException(ErrorCode.QNA_SECRET_FORBIDDEN);
        }

        return QnaDetailResponse.from(qna);
    }

    // QnA 수정 (작성자 본인만 가능, 답변 완료된 QnA는 수정 불가)
    @Transactional
    public QnaDetailResponse updateQna(Long qnaId, Long currentMemberId, QnaUpdateRequest request) {
        Qna qna = qnaRepository.findByIdAndMember_IdAndDeletedAtIsNull(qnaId, currentMemberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.QNA_ACCESS_DENIED));

        if (qna.getStatus() == QnaStatus.ANSWERED) {
            throw new BusinessException(ErrorCode.QNA_ALREADY_ANSWERED);
        }

        qna.update(request.getTitle(), request.getQuestion(), request.getIsPublic());

        return QnaDetailResponse.from(qna);
    }

    // QnA 삭제 (작성자 본인만 가능, 소프트 삭제 처리)
    @Transactional
    public void deleteQna(Long qnaId, Long currentMemberId) {
        Qna qna = qnaRepository.findByIdAndMember_IdAndDeletedAtIsNull(qnaId, currentMemberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.QNA_ACCESS_DENIED));

        qna.softDelete();
    }
}