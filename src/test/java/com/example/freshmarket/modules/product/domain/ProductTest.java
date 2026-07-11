package com.example.freshmarket.modules.product.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ProductTest {

    private Product productWithStatus(SaleStatus status) {
        return Product.builder()
                .productCode("PRD-1")
                .name("테스트 상품")
                .categoryId(1L)
                .supplierId(1L)
                .price(1000)
                .saleStatus(status)
                .storageType(StorageType.COLD)
                .minShelfLifeDays(3)
                .build();
    }

    @Test
    @DisplayName("품절 상태에서 restock()을 호출하면 ON_SALE로 전환된다")
    void restock_fromSoldOut_switchesToOnSale() {
        Product product = productWithStatus(SaleStatus.SOLD_OUT);

        product.restock();

        assertThat(product.getSaleStatus()).isEqualTo(SaleStatus.ON_SALE);
    }

    @Test
    @DisplayName("이미 판매중이면 restock()은 아무 영향이 없다")
    void restock_fromOnSale_staysOnSale() {
        Product product = productWithStatus(SaleStatus.ON_SALE);

        product.restock();

        assertThat(product.getSaleStatus()).isEqualTo(SaleStatus.ON_SALE);
    }

    @Test
    @DisplayName("판매중지(OFF_SALE) 상품은 restock()으로 자동 전환되지 않는다")
    void restock_fromOffSale_staysOffSale() {
        Product product = productWithStatus(SaleStatus.OFF_SALE);

        product.restock();

        assertThat(product.getSaleStatus()).isEqualTo(SaleStatus.OFF_SALE);
    }
}
