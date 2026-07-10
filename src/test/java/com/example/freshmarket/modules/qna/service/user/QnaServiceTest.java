package com.example.freshmarket.modules.qna.service.user;

import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import com.example.freshmarket.modules.qna.domain.Qna;
import com.example.freshmarket.modules.qna.domain.QnaStatus;
import com.example.freshmarket.modules.qna.dto.user.QnaListResponse;
import com.example.freshmarket.modules.qna.dto.user.QnaUpdateRequest;
import com.example.freshmarket.modules.qna.repository.QnaRepository;
import com.example.freshmarket.modules.qna.dto.user.QnaDetailResponse;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class QnaServiceTest {

    @Mock
    private QnaRepository qnaRepository;

    @InjectMocks
    private QnaService qnaService;

    private static final Long PRODUCT_ID = 1L;
    private static final Long QNA_ID = 10L;
    private static final Long OWNER_ID = 100L;
    private static final Long OTHER_MEMBER_ID = 200L;

    @Nested
    @DisplayName("QnA 목록 조회")
    class GetQnaList {

        @Test
        @DisplayName("공개 글은 마스킹 없이 그대로 반환된다")
        void publicQna_notMasked() {
            Qna qna = mockQna(QNA_ID, OWNER_ID, true, QnaStatus.WAITING);
            Pageable pageable = PageRequest.of(0, 10);
            Page<Qna> page = new PageImpl<>(List.of(qna));

            given(qnaRepository.findAllByProductIdAndDeletedAtIsNull(PRODUCT_ID, pageable))
                    .willReturn(page);

            Page<QnaListResponse> result = qnaService.getQnaList(PRODUCT_ID, OTHER_MEMBER_ID, false, pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getIsSecret()).isFalse();
            assertThat(result.getContent().get(0).getTitle()).isEqualTo("제목");
        }

        @Test
        @DisplayName("비공개 글은 작성자가 아니면 제목이 마스킹된다")
        void secretQna_maskedForNonOwner() {
            Qna qna = mockQna(QNA_ID, OWNER_ID, false, QnaStatus.WAITING);
            Pageable pageable = PageRequest.of(0, 10);
            Page<Qna> page = new PageImpl<>(List.of(qna));

            given(qnaRepository.findAllByProductIdAndDeletedAtIsNull(PRODUCT_ID, pageable))
                    .willReturn(page);

            Page<QnaListResponse> result = qnaService.getQnaList(PRODUCT_ID, OTHER_MEMBER_ID, false, pageable);

            assertThat(result.getContent().get(0).getIsSecret()).isTrue();
            assertThat(result.getContent().get(0).getTitle()).isEqualTo("비밀글입니다.");
        }

        @Test
        @DisplayName("비공개 글이어도 작성자 본인에게는 마스킹되지 않는다")
        void secretQna_notMaskedForOwner() {
            Qna qna = mockQna(QNA_ID, OWNER_ID, false, QnaStatus.WAITING);
            Pageable pageable = PageRequest.of(0, 10);
            Page<Qna> page = new PageImpl<>(List.of(qna));

            given(qnaRepository.findAllByProductIdAndDeletedAtIsNull(PRODUCT_ID, pageable))
                    .willReturn(page);

            Page<QnaListResponse> result = qnaService.getQnaList(PRODUCT_ID, OWNER_ID, false, pageable);

            assertThat(result.getContent().get(0).getIsSecret()).isFalse();
        }

        @Test
        @DisplayName("비공개 글이어도 관리자에게는 마스킹되지 않는다")
        void secretQna_notMaskedForAdmin() {
            Qna qna = mockQna(QNA_ID, OWNER_ID, false, QnaStatus.WAITING);
            Pageable pageable = PageRequest.of(0, 10);
            Page<Qna> page = new PageImpl<>(List.of(qna));

            given(qnaRepository.findAllByProductIdAndDeletedAtIsNull(PRODUCT_ID, pageable))
                    .willReturn(page);

            Page<QnaListResponse> result = qnaService.getQnaList(PRODUCT_ID, OTHER_MEMBER_ID, true, pageable);

            assertThat(result.getContent().get(0).getIsSecret()).isFalse();
        }
    }

    @Nested
    @DisplayName("QnA 상세 조회")
    class GetQnaDetail {

        @Test
        @DisplayName("공개 글은 누구나 조회할 수 있다")
        void publicQna_anyoneCanView() {
            Qna qna = mockQna(QNA_ID, OWNER_ID, true, QnaStatus.WAITING);
            given(qnaRepository.findById(QNA_ID)).willReturn(Optional.of(qna));

            QnaDetailResponse result = qnaService.getQnaDetail(QNA_ID, OTHER_MEMBER_ID, false);

            assertThat(result.getId()).isEqualTo(QNA_ID);
        }

        @Test
        @DisplayName("존재하지 않는 QnA 조회 시 예외가 발생한다")
        void notFound() {
            given(qnaRepository.findById(QNA_ID)).willReturn(Optional.empty());

            assertThatThrownBy(() -> qnaService.getQnaDetail(QNA_ID, OTHER_MEMBER_ID, false))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.QNA_NOT_FOUND);
        }

        @Test
        @DisplayName("삭제된 QnA 조회 시 예외가 발생한다")
        void deletedQna_notFound() {
            Qna qna = mockQna(QNA_ID, OWNER_ID, true, QnaStatus.WAITING);
            given(qna.getDeletedAt()).willReturn(LocalDateTime.now());
            given(qnaRepository.findById(QNA_ID)).willReturn(Optional.of(qna));

            assertThatThrownBy(() -> qnaService.getQnaDetail(QNA_ID, OTHER_MEMBER_ID, false))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.QNA_NOT_FOUND);
        }

        @Test
        @DisplayName("비공개 글은 작성자가 아니면 조회 시 예외가 발생한다")
        void secretQna_forbiddenForNonOwner() {
            Qna qna = mockQna(QNA_ID, OWNER_ID, false, QnaStatus.WAITING);
            given(qnaRepository.findById(QNA_ID)).willReturn(Optional.of(qna));

            assertThatThrownBy(() -> qnaService.getQnaDetail(QNA_ID, OTHER_MEMBER_ID, false))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.QNA_SECRET_FORBIDDEN);
        }

        @Test
        @DisplayName("비공개 글이어도 관리자는 조회할 수 있다")
        void secretQna_allowedForAdmin() {
            Qna qna = mockQna(QNA_ID, OWNER_ID, false, QnaStatus.WAITING);
            given(qnaRepository.findById(QNA_ID)).willReturn(Optional.of(qna));

            QnaDetailResponse result = qnaService.getQnaDetail(QNA_ID, OTHER_MEMBER_ID, true);

            assertThat(result.getId()).isEqualTo(QNA_ID);
        }
    }

    @Nested
    @DisplayName("QnA 수정")
    class UpdateQna {

        @Test
        @DisplayName("작성자 본인이 수정하면 정상적으로 반영된다")
        void updateSuccess() {
            Qna qna = mockQna(QNA_ID, OWNER_ID, true, QnaStatus.WAITING);
            QnaUpdateRequest request = new QnaUpdateRequest();
            setField(request, "title", "수정된 제목");
            setField(request, "question", "수정된 질문");
            setField(request, "isPublic", false);

            given(qnaRepository.findByIdAndMemberIdAndDeletedAtIsNull(QNA_ID, OWNER_ID))
                    .willReturn(Optional.of(qna));

            qnaService.updateQna(QNA_ID, OWNER_ID, request);

            verify(qna).update("수정된 제목", "수정된 질문", false);
        }

        @Test
        @DisplayName("본인이 작성한 QnA가 아니면 예외가 발생한다")
        void accessDenied() {
            QnaUpdateRequest request = new QnaUpdateRequest();
            given(qnaRepository.findByIdAndMemberIdAndDeletedAtIsNull(QNA_ID, OTHER_MEMBER_ID))
                    .willReturn(Optional.empty());

            assertThatThrownBy(() -> qnaService.updateQna(QNA_ID, OTHER_MEMBER_ID, request))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.QNA_ACCESS_DENIED);
        }

        @Test
        @DisplayName("답변이 완료된 QnA는 수정할 수 없다")
        void alreadyAnswered() {
            Qna qna = mockQna(QNA_ID, OWNER_ID, true, QnaStatus.ANSWERED);
            QnaUpdateRequest request = new QnaUpdateRequest();

            given(qnaRepository.findByIdAndMemberIdAndDeletedAtIsNull(QNA_ID, OWNER_ID))
                    .willReturn(Optional.of(qna));

            assertThatThrownBy(() -> qnaService.updateQna(QNA_ID, OWNER_ID, request))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.QNA_ALREADY_ANSWERED);
        }
    }

    @Nested
    @DisplayName("QnA 삭제")
    class DeleteQna {

        @Test
        @DisplayName("작성자 본인이 삭제하면 소프트 삭제 처리된다")
        void deleteSuccess() {
            Qna qna = mockQna(QNA_ID, OWNER_ID, true, QnaStatus.WAITING);
            given(qnaRepository.findByIdAndMemberIdAndDeletedAtIsNull(QNA_ID, OWNER_ID))
                    .willReturn(Optional.of(qna));

            qnaService.deleteQna(QNA_ID, OWNER_ID);

            verify(qna).softDelete();
        }

        @Test
        @DisplayName("본인이 작성한 QnA가 아니면 삭제 시 예외가 발생한다")
        void accessDenied() {
            given(qnaRepository.findByIdAndMemberIdAndDeletedAtIsNull(QNA_ID, OTHER_MEMBER_ID))
                    .willReturn(Optional.empty());

            assertThatThrownBy(() -> qnaService.deleteQna(QNA_ID, OTHER_MEMBER_ID))
                    .isInstanceOf(BusinessException.class)
                    .hasFieldOrPropertyWithValue("errorCode", ErrorCode.QNA_ACCESS_DENIED);
        }
    }

    private Qna mockQna(Long id, Long memberId, boolean isPublic, QnaStatus status) {
        Qna qna = mock(Qna.class);

        lenient().when(qna.getId()).thenReturn(id);
        lenient().when(qna.getMemberId()).thenReturn(memberId);
        lenient().when(qna.getProductId()).thenReturn(PRODUCT_ID);
        lenient().when(qna.getTitle()).thenReturn("제목");
        lenient().when(qna.getQuestion()).thenReturn("질문");
        lenient().when(qna.getIsPublic()).thenReturn(isPublic);
        lenient().when(qna.getStatus()).thenReturn(status);
        lenient().when(qna.getAnsweredBy()).thenReturn(null);

        return qna;
    }

    private void setField(Object target, String fieldName, Object value) {
        try {
            var field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}