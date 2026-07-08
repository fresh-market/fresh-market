package com.example.freshmarket.modules.user_product.product.domain;

import com.example.freshmarket.common.entity.BaseMutableTimeEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Table(name = "product", uniqueConstraints = @UniqueConstraint(columnNames = "product_code"))
@AttributeOverride(name = "id", column = @Column(name = "product_id"))
@Entity
@Getter
@ToString(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product extends BaseMutableTimeEntity {

    @Column(name = "product_code", nullable = false, length = 50, unique = true)
    private String productCode;

    @ToString.Include
    @Column(name = "name", nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Column(name = "price", nullable = false)
    private Integer price;

    @Enumerated(EnumType.STRING)
    @Column(name = "sale_status", nullable = false)
    private SaleStatus saleStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "storage_type", nullable = false)
    private StorageType storageType;

    @Column(name = "min_shelf_life_days", nullable = false)
    private Integer minShelfLifeDays;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}