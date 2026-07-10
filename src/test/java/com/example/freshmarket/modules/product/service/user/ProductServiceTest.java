package com.example.freshmarket.modules.product.service.user;

import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import com.example.freshmarket.modules.product.domain.*;
import com.example.freshmarket.modules.product.repository.CategoryRepository;
import com.example.freshmarket.modules.product.dto.user.ProductDetailResponse;
import com.example.freshmarket.modules.product.dto.user.ProductListResponse;
import com.example.freshmarket.modules.product.repository.ProductRepository;
import com.example.freshmarket.modules.product.repository.SupplierRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @InjectMocks
    private ProductService productService;

    private Product createProduct(Long id, String name, Long categoryId, Long supplierId) {
        Product product = Product.builder()
                .productCode("PRD-" + id)
                .name(name)
                .categoryId(categoryId)
                .supplierId(supplierId)
                .price(10000)
                .saleStatus(SaleStatus.ON_SALE)
                .storageType(StorageType.ROOM)
                .build();
        ReflectionTestUtils.setField(product, "id", id);
        return product;
    }

    @Test
    @DisplayName("카테고리 필터 없이 상품 목록 조회 성공")
    void getProductList_withoutCategory_success() {
        Pageable pageable = PageRequest.of(0, 20);
        Product product = createProduct(1L, "테스트 상품", 1L, 1L);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);

        given(productRepository.findAllBySaleStatusAndDeletedAtIsNull(SaleStatus.ON_SALE, pageable))
                .willReturn(page);

        Page<ProductListResponse> result = productService.getProductList(null, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("테스트 상품");
    }

    @Test
    @DisplayName("카테고리 필터 적용해서 상품 목록 조회 성공")
    void getProductList_withCategory_success() {
        Long categoryId = 3L;
        Pageable pageable = PageRequest.of(0, 20);
        Product product = createProduct(2L, "채소 상품", categoryId, 1L);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);

        given(productRepository.findAllBySaleStatusAndCategoryIdAndDeletedAtIsNull(
                SaleStatus.ON_SALE, categoryId, pageable))
                .willReturn(page);

        Page<ProductListResponse> result = productService.getProductList(categoryId, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("채소 상품");
    }

    @Test
    @DisplayName("상품명 검색 성공")
    void searchByName_success() {
        String keyword = "사과";
        Pageable pageable = PageRequest.of(0, 20);
        Product product = createProduct(3L, "사과 1kg", 2L, 2L);
        Page<Product> page = new PageImpl<>(List.of(product), pageable, 1);

        given(productRepository.findAllByNameContainingAndSaleStatusAndDeletedAtIsNull(
                keyword, SaleStatus.ON_SALE, pageable))
                .willReturn(page);

        Page<ProductListResponse> result = productService.searchByName(keyword, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("사과 1kg");
    }

    @Test
    @DisplayName("검색 결과가 없으면 빈 페이지 반환")
    void searchByName_empty() {
        String keyword = "존재하지않는상품";
        Pageable pageable = PageRequest.of(0, 20);
        Page<Product> emptyPage = new PageImpl<>(List.of(), pageable, 0);

        given(productRepository.findAllByNameContainingAndSaleStatusAndDeletedAtIsNull(
                keyword, SaleStatus.ON_SALE, pageable))
                .willReturn(emptyPage);

        Page<ProductListResponse> result = productService.searchByName(keyword, pageable);

        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isEqualTo(0);
    }

    @Test
    @DisplayName("상품 상세 조회 성공")
    void getProductDetail_success() {
        Long productId = 1L;
        Long categoryId = 10L;
        Long supplierId = 20L;
        Product product = createProduct(productId, "테스트 상품", categoryId, supplierId);

        Category category = Category.builder().name("채소").build();
        ReflectionTestUtils.setField(category, "id", categoryId);
        Supplier supplier = Supplier.builder().name("싱싱팜").build();
        ReflectionTestUtils.setField(supplier, "id", supplierId);

        given(productRepository.findById(productId)).willReturn(Optional.of(product));
        given(categoryRepository.findById(categoryId)).willReturn(Optional.of(category));
        given(supplierRepository.findById(supplierId)).willReturn(Optional.of(supplier));

        ProductDetailResponse response = productService.getProductDetail(productId);

        assertThat(response.getId()).isEqualTo(productId);
        assertThat(response.getName()).isEqualTo("테스트 상품");
        assertThat(response.getCategoryName()).isEqualTo("채소");
        assertThat(response.getSupplierName()).isEqualTo("싱싱팜");
    }

    @Test
    @DisplayName("존재하지 않는 상품 조회 시 BusinessException(PRODUCT_NOT_FOUND) 발생")
    void getProductDetail_notFound() {
        Long productId = 999L;
        given(productRepository.findById(productId)).willReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductDetail(productId))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getErrorCode())
                        .isEqualTo(ErrorCode.PRODUCT_NOT_FOUND));
    }

    @Test
    @DisplayName("존재하지 않는 카테고리면 BusinessException(CATEGORY_NOT_FOUND) 발생")
    void getProductDetail_categoryNotFound() {
        Long productId = 1L;
        Long categoryId = 10L;
        Product product = createProduct(productId, "테스트 상품", categoryId, 20L);

        given(productRepository.findById(productId)).willReturn(Optional.of(product));
        given(categoryRepository.findById(categoryId)).willReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductDetail(productId))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getErrorCode())
                        .isEqualTo(ErrorCode.CATEGORY_NOT_FOUND));
    }
}