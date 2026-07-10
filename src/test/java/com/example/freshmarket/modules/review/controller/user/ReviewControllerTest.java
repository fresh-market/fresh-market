package com.example.freshmarket.modules.review.controller.user;

import com.example.freshmarket.modules.review.dto.user.*;
import com.example.freshmarket.modules.review.service.user.ReviewService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReviewController.class)
@AutoConfigureMockMvc(addFilters = false)
class ReviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private ReviewService reviewService;

    @Test
    @DisplayName("리뷰 작성 성공 시 201 반환")
    void createReview_success() throws Exception {
        ReviewCreateRequest request = ReviewCreateRequest.builder()
                .productId(10L).orderItemId(100L).rating(5).title("제목").content("내용")
                .build();
        ReviewCreateResponse response = ReviewCreateResponse.builder()
                .id(1L).createdAt(LocalDateTime.now()).build();

        when(reviewService.createReview(anyLong(), any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/reviews")
                        .requestAttr("memberId", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.id").value(1L));
    }

    @Test
    @DisplayName("평점 누락 시 400 반환")
    void createReview_validationFail() throws Exception {
        String invalidJson = """
                {"productId":10,"orderItemId":100,"title":"제목","content":"내용"}
                """;

        mockMvc.perform(post("/api/v1/reviews")
                        .requestAttr("memberId", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("상품별 리뷰 목록 조회 성공")
    void getReviewsByProduct_success() throws Exception {
        ReviewListResponse response = ReviewListResponse.builder()
                .reviews(List.of())
                .page(0).size(10).totalElements(0).totalPages(0)
                .build();

        when(reviewService.getReviewsByProduct(eq(10L), any())).thenReturn(response);

        mockMvc.perform(get("/api/v1/reviews/products/10")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));
    }

    @Test
    @DisplayName("리뷰 상세 조회 성공")
    void getReview_success() throws Exception {
        ReviewDetailResponse response = ReviewDetailResponse.builder()
                .id(1L).productId(10L).productName("연어")
                .memberId(1L).memberNickname("홍길동")
                .rating(5).title("제목").content("내용")
                .isPublic(true).createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .build();

        when(reviewService.getReview(1L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/reviews/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1L))
                .andExpect(jsonPath("$.data.rating").value(5));
    }

    @Test
    @DisplayName("리뷰 수정 성공")
    void updateReview_success() throws Exception {
        ReviewUpdateRequest request = ReviewUpdateRequest.builder()
                .rating(4).title("수정제목").content("수정내용")
                .build();
        ReviewDetailResponse response = ReviewDetailResponse.builder()
                .id(1L).rating(4).title("수정제목").content("수정내용").isPublic(true)
                .build();

        when(reviewService.updateReview(anyLong(), anyLong(), any())).thenReturn(response);

        mockMvc.perform(patch("/api/v1/reviews/1")
                        .requestAttr("memberId", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.rating").value(4));
    }

    @Test
    @DisplayName("리뷰 삭제 성공 시 204 반환")
    void deleteReview_success() throws Exception {
        mockMvc.perform(delete("/api/v1/reviews/1")
                        .requestAttr("memberId", 1L))
                .andExpect(status().isNoContent());
    }
}