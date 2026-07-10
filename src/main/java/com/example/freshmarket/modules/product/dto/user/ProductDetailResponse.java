package com.example.freshmarket.modules.product.dto.user;

import com.example.freshmarket.modules.product.domain.Product;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class ProductDetailResponse {
    private Long id;
    private String productCode;
    private String name;
    private String categoryName;
    private String supplierName;
    private Integer price;
    private String saleStatus;
    private String storageType;
    private Integer minShelfLifeDays;
    private String description;
    private List<String> imageUrls;
    private LocalDateTime createdAt;

    public static ProductDetailResponse of(Product product, String categoryName, String supplierName) {
        return ProductDetailResponse.builder()
                .id(product.getId())
                .productCode(product.getProductCode())
                .name(product.getName())
                .categoryName(categoryName)
                .supplierName(supplierName)
                .price(product.getPrice())
                .saleStatus(product.getSaleStatus().name())
                .storageType(product.getStorageType().name())
                .minShelfLifeDays(product.getMinShelfLifeDays())
                .description(product.getDescription())
                .createdAt(product.getCreatedAt())
                .build();
    }

}