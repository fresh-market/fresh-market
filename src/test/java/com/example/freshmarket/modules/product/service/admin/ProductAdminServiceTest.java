package com.example.freshmarket.modules.product.service.admin;

import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import com.example.freshmarket.modules.product.domain.*;
import com.example.freshmarket.modules.product.dto.admin.ProductUpsertRequest;
import com.example.freshmarket.modules.product.repository.CategoryRepository;
import com.example.freshmarket.modules.product.repository.ProductRepository;
import com.example.freshmarket.modules.product.repository.StockLotRepository;
import com.example.freshmarket.modules.product.repository.SupplierRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ProductAdminServiceTest {

    @Mock private ProductRepository productRepository;
    @Mock private SupplierRepository supplierRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private StockLotRepository stockLotRepository;

    @InjectMocks
    private ProductAdminService productAdminService;

    private Supplier supplier(Long id, String name) {
        Supplier supplier = Supplier.builder().name(name).build();
        ReflectionTestUtils.setField(supplier, "id", id);
        return supplier;
    }

    private Category category(Long id, String name) {
        Category category = Category.builder().name(name).build();
        ReflectionTestUtils.setField(category, "id", id);
        return category;
    }

    private Product product(Long id, String name, Long supplierId, SaleStatus status, Integer minShelfLife) {
        Product product = Product.builder()
                .productCode("PRD-" + id)
                .name(name)
                .categoryId(1L)
                .supplierId(supplierId)
                .price(5000)
                .saleStatus(status)
                .storageType(StorageType.COLD)
                .minShelfLifeDays(minShelfLife)
                .build();
        ReflectionTestUtils.setField(product, "id", id);
        return product;
    }

    private ProductUpsertRequest request(String productName, String supplierName, String category,
            Integer minShelfLifeDays, LocalDate expirationDate, Integer quantity) {
        return new ProductUpsertRequest(productName, supplierName, category, 5000,
                null, null, minShelfLifeDays, expirationDate, quantity, "설명");
    }

    @Test
    @DisplayName("품절 상품에 유효기한이 충분한 재고가 입고되면 ON_SALE로 전환되고 StockLot이 저장된다")
    void receiveProduct_existingSoldOutProduct_restocksAndSavesLot() {
        Supplier supplier = supplier(1L, "공급자A");
        Product existing = product(10L, "사과", 1L, SaleStatus.SOLD_OUT, 3);
        ProductUpsertRequest req = request("사과", "공급자A", "과일", 3,
                LocalDate.now().plusDays(10), 30);

        given(supplierRepository.findByName("공급자A")).willReturn(Optional.of(supplier));
        given(productRepository.findByNameAndSupplierId("사과", 1L)).willReturn(Optional.of(existing));

        productAdminService.receiveProduct(req);

        assertThat(existing.getSaleStatus()).isEqualTo(SaleStatus.ON_SALE);
        ArgumentCaptor<StockLot> lotCaptor = ArgumentCaptor.forClass(StockLot.class);
        verify(stockLotRepository).save(lotCaptor.capture());
        assertThat(lotCaptor.getValue().getProductId()).isEqualTo(10L);
        assertThat(lotCaptor.getValue().getStatus()).isEqualTo(LotStatus.AVAILABLE);
    }

    @Test
    @DisplayName("유통기한이 최소 잔여기한보다 짧으면 예외가 발생하고 재고/상품 상태는 변경되지 않는다")
    void receiveProduct_insufficientShelfLife_throwsAndDoesNotMutate() {
        Supplier supplier = supplier(1L, "공급자A");
        Product existing = product(10L, "사과", 1L, SaleStatus.SOLD_OUT, 10);
        ProductUpsertRequest req = request("사과", "공급자A", "과일", 10,
                LocalDate.now().plusDays(3), 30);

        given(supplierRepository.findByName("공급자A")).willReturn(Optional.of(supplier));
        given(productRepository.findByNameAndSupplierId("사과", 1L)).willReturn(Optional.of(existing));

        assertThatThrownBy(() -> productAdminService.receiveProduct(req))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.INVALID_EXPIRE_DATE);

        assertThat(existing.getSaleStatus()).isEqualTo(SaleStatus.SOLD_OUT);
        verify(stockLotRepository, never()).save(any());
    }

    @Test
    @DisplayName("동일한 이름+공급자의 상품이 없으면 새로 생성 후 재고를 등록한다")
    void receiveProduct_newProduct_createsProductAndLot() {
        Supplier supplier = supplier(1L, "공급자A");
        Category category = category(2L, "과일");
        ProductUpsertRequest req = request("바나나", "공급자A", "과일", 3,
                LocalDate.now().plusDays(10), 20);

        given(supplierRepository.findByName("공급자A")).willReturn(Optional.of(supplier));
        given(productRepository.findByNameAndSupplierId("바나나", 1L)).willReturn(Optional.empty());
        given(categoryRepository.findByName("과일")).willReturn(Optional.of(category));
        given(productRepository.save(any(Product.class))).willAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            ReflectionTestUtils.setField(p, "id", 99L);
            return p;
        });

        productAdminService.receiveProduct(req);

        verify(productRepository).save(any(Product.class));
        ArgumentCaptor<StockLot> lotCaptor = ArgumentCaptor.forClass(StockLot.class);
        verify(stockLotRepository).save(lotCaptor.capture());
        assertThat(lotCaptor.getValue().getProductId()).isEqualTo(99L);
    }

    @Test
    @DisplayName("존재하지 않는 공급자면 INVALID_SUPPLIER_NAME 예외가 발생한다")
    void receiveProduct_unknownSupplier_throws() {
        given(supplierRepository.findByName("없는공급자")).willReturn(Optional.empty());
        ProductUpsertRequest req = request("사과", "없는공급자", "과일", 3, LocalDate.now().plusDays(10), 10);

        assertThatThrownBy(() -> productAdminService.receiveProduct(req))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.INVALID_SUPPLIER_NAME);
    }

    @Test
    @DisplayName("신규 상품인데 존재하지 않는 카테고리면 CATEGORY_NOT_FOUND 예외가 발생한다")
    void receiveProduct_newProductUnknownCategory_throws() {
        Supplier supplier = supplier(1L, "공급자A");
        given(supplierRepository.findByName("공급자A")).willReturn(Optional.of(supplier));
        given(productRepository.findByNameAndSupplierId("바나나", 1L)).willReturn(Optional.empty());
        given(categoryRepository.findByName("없는카테고리")).willReturn(Optional.empty());
        ProductUpsertRequest req = request("바나나", "공급자A", "없는카테고리", 3, LocalDate.now().plusDays(10), 10);

        assertThatThrownBy(() -> productAdminService.receiveProduct(req))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.CATEGORY_NOT_FOUND);
    }
}
