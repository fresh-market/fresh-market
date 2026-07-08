package com.example.freshmarket.modules.user_product.product.controller;

import com.example.freshmarket.modules.user_product.product.dto.ProductDetailResponse;
import com.example.freshmarket.modules.user_product.product.dto.ProductListResponse;
import com.example.freshmarket.modules.user_product.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/user-product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // 상품 목록/메인 조회 (카테고리 필터 선택)
    @GetMapping
    public Page<ProductListResponse> getProductList(
            @RequestParam(required = false) Long categoryId,
            @PageableDefault(size = 20, sort = "createdAt",
                    direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return productService.getProductList(categoryId, pageable);
    } // getProductList

    // 상품명 검색
    @GetMapping("/search")
    public Page<ProductListResponse> search(
            @RequestParam String keyword,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return productService.searchByName(keyword, pageable);
    } // search

    // 상품 상세 조회
    @GetMapping("/{id}")
    public ProductDetailResponse getDetail(@PathVariable Long id) {
        return productService.getProductDetail(id);
    } // getDetail

}
