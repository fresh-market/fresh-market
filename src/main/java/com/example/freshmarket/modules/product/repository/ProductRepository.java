package com.example.freshmarket.modules.product.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.freshmarket.modules.product.domain.Product;
import com.example.freshmarket.modules.product.domain.SaleStatus;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    // 카테고리 별 상품 조회 (판매 중인 상품만)
    Page<Product> findAllBySaleStatusAndCategory_IdAndDeletedAtIsNull(
            SaleStatus saleStatus, Long categoryId, Pageable pageable);

    Page<Product> findAllBySaleStatusAndCategoryIdAndDeletedAtIsNull(
            SaleStatus saleStatus, Long categoryId, Pageable pageable);

    // 판매 중인 전체 상품 조회 (메인 페이지 용)
    Page<Product> findAllBySaleStatusAndDeletedAtIsNull(
            SaleStatus saleStatus, Pageable pageable);

    // 상품명으로 조회(판매 중인 상품만)
    Page<Product> findAllByNameContainingAndSaleStatusAndDeletedAtIsNull(
            String keyword, SaleStatus saleStatus, Pageable pageable);

    Optional<Product> findByNameAndSupplierId(String name, Long id);
}
