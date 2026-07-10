package com.example.freshmarket.modules.product.service.user;

import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import com.example.freshmarket.modules.product.domain.Category;
import com.example.freshmarket.modules.product.domain.Product;
import com.example.freshmarket.modules.product.domain.SaleStatus;
import com.example.freshmarket.modules.product.domain.Supplier;
import com.example.freshmarket.modules.product.dto.user.ProductDetailResponse;
import com.example.freshmarket.modules.product.dto.user.ProductListResponse;
import com.example.freshmarket.modules.product.repository.CategoryRepository;
import com.example.freshmarket.modules.product.repository.ProductRepository;
import com.example.freshmarket.modules.product.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    // 상품 목록 / 메인 조회 (카테고리 필터)
    public Page<ProductListResponse> getProductList(Long categoryId, Pageable pageable) {
        Page<Product> products = (categoryId != null) ?
                productRepository.findAllBySaleStatusAndCategoryIdAndDeletedAtIsNull(
                        SaleStatus.ON_SALE, categoryId, pageable)
                : productRepository.findAllBySaleStatusAndDeletedAtIsNull(
                SaleStatus.ON_SALE, pageable);

        return products.map(ProductListResponse::from);

    } // getProductList

    // 상품명 검색
    public Page<ProductListResponse> searchByName(String keyword, Pageable pageable) {
        Page<Product> products = productRepository
                .findAllByNameContainingAndSaleStatusAndDeletedAtIsNull(
                        keyword, SaleStatus.ON_SALE, pageable
                );
        return products.map(ProductListResponse::from);
    }

    // 상품 상세 조회
    public ProductDetailResponse getProductDetail(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

        Category category = categoryRepository.findById(product.getCategoryId())
                .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));

        Supplier supplier = supplierRepository.findById(product.getSupplierId())
                .orElseThrow(() -> new BusinessException(ErrorCode.SUPPLIER_NOT_FOUND));

        return ProductDetailResponse.of(product, category.getName(), supplier.getName());
    }

}