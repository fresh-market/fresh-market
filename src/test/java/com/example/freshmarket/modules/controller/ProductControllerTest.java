package com.example.freshmarket.modules.controller;

import com.example.freshmarket.modules.user_product.product.controller.ProductController;
import com.example.freshmarket.modules.user_product.product.dto.ProductDetailResponse;
import com.example.freshmarket.modules.user_product.product.dto.ProductListResponse;
import com.example.freshmarket.modules.user_product.product.service.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    @DisplayName("상품 목록 조회 성공 - 카테고리 필터 없음")
    @WithMockUser
    void getProductList_success() throws Exception {
        ProductListResponse item = ProductListResponse.builder()
                .id(1L)
                .name("테스트 상품")
                .price(10000)
                .build();
        var page = new PageImpl<>(List.of(item), PageRequest.of(0, 20), 1);

        given(productService.getProductList(any(), any())).willReturn(page);

        mockMvc.perform(get("/api/user-product"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("테스트 상품"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("상품 목록 조회 성공 - 카테고리 필터 적용")
    @WithMockUser
    void getProductList_withCategoryId_success() throws Exception {
        Long categoryId = 3L;
        ProductListResponse item = ProductListResponse.builder()
                .id(2L)
                .name("채소 상품")
                .price(5000)
                .build();
        var page = new PageImpl<>(List.of(item), PageRequest.of(0, 20), 1);

        given(productService.getProductList(any(), any())).willReturn(page);

        mockMvc.perform(get("/api/user-product").param("categoryId", String.valueOf(categoryId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("채소 상품"));
    }

    @Test
    @DisplayName("상품명 검색 성공")
    @WithMockUser
    void search_success() throws Exception {
        String keyword = "사과";
        ProductListResponse item = ProductListResponse.builder()
                .id(3L)
                .name("사과 1kg")
                .price(8000)
                .build();
        var page = new PageImpl<>(List.of(item), PageRequest.of(0, 20), 1);

        given(productService.searchByName(anyString(), any())).willReturn(page);

        mockMvc.perform(get("/api/user-product/search").param("keyword", keyword))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("사과 1kg"));
    }

    @Test
    @DisplayName("상품 검색 시 keyword 파라미터 누락하면 400 에러")
    @WithMockUser
    void search_missingKeyword_badRequest() throws Exception {
        mockMvc.perform(get("/api/user-product/search"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("상품 상세 조회 성공")
    @WithMockUser
    void getDetail_success() throws Exception {
        Long productId = 1L;
        ProductDetailResponse response = ProductDetailResponse.builder()
                .id(productId)
                .productCode("PRD-001")
                .name("테스트 상품")
                .categoryName("채소")
                .supplierName("싱싱팜")
                .price(10000)
                .saleStatus("ON_SALE")
                .storageType("COLD")
                .minShelfLifeDays(3)
                .description("신선한 상품입니다")
                .createdAt(LocalDateTime.now())
                .build();

        given(productService.getProductDetail(productId)).willReturn(response);

        mockMvc.perform(get("/api/user-product/{id}", productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productCode").value("PRD-001"))
                .andExpect(jsonPath("$.name").value("테스트 상품"))
                .andExpect(jsonPath("$.categoryName").value("채소"));
    }
}