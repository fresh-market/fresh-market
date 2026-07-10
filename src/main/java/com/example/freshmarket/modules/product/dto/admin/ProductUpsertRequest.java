package com.example.freshmarket.modules.product.dto.admin;

import java.time.LocalDate;

import com.example.freshmarket.modules.product.domain.Category;
import com.example.freshmarket.modules.product.domain.Product;
import com.example.freshmarket.modules.product.domain.SaleStatus;
import com.example.freshmarket.modules.product.domain.StorageType;
import com.example.freshmarket.utils.SUtil;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProductUpsertRequest(
        @NotBlank(message = "상품명은 필수 항목입니다.") String productName,
        @NotBlank(message = "공급자명은 필수 항목입니다.") String supplierName,
        @NotBlank(message = "카테고리는 필수 항목입니다.") String category,
        @NotNull(message = "가격은 필수 항목입니다") @Min(value = 0, message = "가격은 음수 불가입니다.") Integer price,
        SaleStatus saleStatus, StorageType storageType,
        @NotNull(message = "최소 잔여 유통기한은 필수 항목입니다.") @Min(value = 0, message = "최소 잔여 유통기한은 음수 불가입니다.") Integer minShelfLifeDays,
        @NotNull(message = "유통기한은 필수 항목입니다.") LocalDate expirationDate,
        @NotNull(message = "수량은 필수 항목입니다") @Min(value = 0, message = "수량은 음수 불가입니다.") Integer quantity,
        String description) {

    public Product toEntity(Long supplierId, Category category) {
        return Product.builder()
                .productCode(SUtil.generateProCode(category.getName().substring(0, 3)))
                .name(this.productName())
                .categoryId(category.getId())
                .supplierId(supplierId)
                .price(this.price())
                .saleStatus(this.saleStatus() != null ? this.saleStatus() : SaleStatus.OFF_SALE)
                .storageType(this.storageType() != null ? this.storageType() : StorageType.COLD)
                .minShelfLifeDays(this.minShelfLifeDays())
                .description(this.description())
                .build();
    }
}
