package com.example.freshmarket.modules.product.dto.user;

import com.example.freshmarket.modules.product.domain.Product;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ProductListResponse {
    private Long id;
    private String productCode;
    private String name;
    private Integer price;
    private String saleStatus;
    private String mainImageUrl;

    public static ProductListResponse from(Product product) {
        return ProductListResponse.builder()
                .id(product.getId())
                .productCode(product.getProductCode())
                .name(product.getName())
                .price(product.getPrice())
                .saleStatus(product.getSaleStatus().name())
                .build();
    }

}