package com.example.freshmarket.product;

import com.example.freshmarket.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

// Todo: 상품팀 개발 위해 order F11 개발용으로 임시 생성한 엔티티입니다.
// merge할 때 상품팀이 만든 실제 Product 엔티티로 합치거나 교체해주세요. (V1__init_schema.sql product 테이블 기준)
@Entity
@Table(name = "product")
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AttributeOverride(name = "id", column = @Column(name = "product_id"))
public class Product extends BaseEntity {

    @Column(name = "product_code", nullable = false, length = 50)
    private String productCode;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(name = "category_id", nullable = false)
    private Long categoryId;

    @Column(name = "supplier_id", nullable = false)
    private Long supplierId;

    @Column(nullable = false)
    private int price;

    @Enumerated(EnumType.STRING)
    @Column(name = "sale_status", nullable = false, length = 20)
    private ProductSaleStatus saleStatus = ProductSaleStatus.ON_SALE;

    @Enumerated(EnumType.STRING)
    @Column(name = "storage_type", nullable = false, length = 20)
    private ProductStorageType storageType;

    @Column(name = "min_shelf_life_days", nullable = false)
    private int minShelfLifeDays = 0;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Builder
    private Product(String productCode, String name, Long categoryId, Long supplierId, int price,
                     ProductSaleStatus saleStatus, ProductStorageType storageType, int minShelfLifeDays,
                     String description) {
        this.productCode = productCode;
        this.name = name;
        this.categoryId = categoryId;
        this.supplierId = supplierId;
        this.price = price;
        this.saleStatus = saleStatus != null ? saleStatus : ProductSaleStatus.ON_SALE;
        this.storageType = storageType;
        this.minShelfLifeDays = minShelfLifeDays;
        this.description = description;
    }

    public boolean isOnSale() {
        return this.saleStatus == ProductSaleStatus.ON_SALE;
    }
}
