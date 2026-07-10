package com.example.freshmarket.modules.qna.controller.user;

import com.example.freshmarket.modules.qna.domain.QnaStatus;
import com.example.freshmarket.modules.qna.dto.user.QnaDetailResponse;
import com.example.freshmarket.modules.qna.dto.user.QnaListResponse;
import com.example.freshmarket.modules.qna.service.user.QnaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(QnaController.class)
@AutoConfigureMockMvc(addFilters = false)
class QnaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private QnaService qnaService;

    private static final Long PRODUCT_ID = 1L;
    private static final Long QNA_ID = 10L;
    private static final Long MEMBER_ID = 100L;

    @Test
    @DisplayName("QnA 목록 조회 성공")
    void getQnaList_success() throws Exception {
        QnaListResponse response = QnaListResponse.builder()
                .id(QNA_ID)
                .productId(PRODUCT_ID)
                .title("배송 관련 문의")
                .isPublic(true)
                .status(QnaStatus.WAITING.name())
                .createdAt(LocalDateTime.now())
                .isSecret(false)
                .build();
        Page<QnaListResponse> page = new PageImpl<>(List.of(response), PageRequest.of(0, 10), 1);

        given(qnaService.getQnaList(eq(PRODUCT_ID), eq(MEMBER_ID), eq(false), any(Pageable.class)))
                .willReturn(page);

        mockMvc.perform(get("/api/v1/products/{productId}/qnas", PRODUCT_ID)
                        .param("currentMemberId", String.valueOf(MEMBER_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].id").value(QNA_ID))
                .andExpect(jsonPath("$.data.content[0].title").value("배송 관련 문의"));
    }

    @Test
    @DisplayName("QnA 상세 조회 성공")
    void getQnaDetail_success() throws Exception {
        QnaDetailResponse response = QnaDetailResponse.builder()
                .id(QNA_ID)
                .productId(PRODUCT_ID)
                .memberId(MEMBER_ID)
                .title("배송 관련 문의")
                .question("언제 배송되나요?")
                .isPublic(true)
                .status(QnaStatus.WAITING.name())
                .createdAt(LocalDateTime.now())
                .build();

        given(qnaService.getQnaDetail(eq(QNA_ID), eq(MEMBER_ID), eq(false)))
                .willReturn(response);

        mockMvc.perform(get("/api/v1/products/{productId}/qnas/{qnaId}", PRODUCT_ID, QNA_ID)
                        .param("currentMemberId", String.valueOf(MEMBER_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(QNA_ID))
                .andExpect(jsonPath("$.data.question").value("언제 배송되나요?"));
    }

    @Test
    @DisplayName("QnA 수정 성공")
    void updateQna_success() throws Exception {
        String requestBody = """
                {
                    "title": "수정된 제목",
                    "question": "수정된 질문",
                    "isPublic": false
                }
                """;

        QnaDetailResponse response = QnaDetailResponse.builder()
                .id(QNA_ID)
                .productId(PRODUCT_ID)
                .memberId(MEMBER_ID)
                .title("수정된 제목")
                .question("수정된 질문")
                .isPublic(false)
                .status(QnaStatus.WAITING.name())
                .createdAt(LocalDateTime.now())
                .build();

        given(qnaService.updateQna(eq(QNA_ID), eq(MEMBER_ID), any()))
                .willReturn(response);

        mockMvc.perform(patch("/api/v1/products/{productId}/qnas/{qnaId}", PRODUCT_ID, QNA_ID)
                        .param("currentMemberId", String.valueOf(MEMBER_ID))
                        .contentType("application/json")
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("수정된 제목"))
                .andExpect(jsonPath("$.data.isPublic").value(false));
    }

    @Test
    @DisplayName("QnA 수정 시 제목이 없으면 400 에러가 발생한다")
    void updateQna_blankTitle_fail() throws Exception {
        String requestBody = """
                {
                    "title": "",
                    "question": "수정된 질문",
                    "isPublic": false
                }
                """;

        mockMvc.perform(patch("/api/v1/products/{productId}/qnas/{qnaId}", PRODUCT_ID, QNA_ID)
                        .param("currentMemberId", String.valueOf(MEMBER_ID))
                        .contentType("application/json")
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("QnA 삭제 성공")
    void deleteQna_success() throws Exception {
        mockMvc.perform(delete("/api/v1/products/{productId}/qnas/{qnaId}", PRODUCT_ID, QNA_ID)
                        .param("currentMemberId", String.valueOf(MEMBER_ID)))
                .andExpect(status().isNoContent());

        verify(qnaService).deleteQna(QNA_ID, MEMBER_ID);
    }
}