package com.example.freshmarket.modules.product.domain;

import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StockLotTest {

    @Test
    @DisplayName("잔여 유통기한이 최소 유통기한 이상이면 AVAILABLE 상태로 생성된다")
    void create_withSufficientShelfLife_success() {
        StockLot lot = StockLot.builder()
                .productId(1L)
                .receivedDate(LocalDate.of(2026, 7, 11))
                .expiryDate(LocalDate.of(2026, 7, 20))
                .quantity(50)
                .productMinShelfLife(5)
                .daysUntilExpiry(9)
                .build();

        assertThat(lot.getStatus()).isEqualTo(LotStatus.AVAILABLE);
        assertThat(lot.getInitialQty()).isEqualTo(50);
        assertThat(lot.getAvailableQty()).isEqualTo(50);
    }

    @Test
    @DisplayName("잔여 유통기한이 최소 유통기한과 정확히 같으면 생성에 성공한다 (경계값)")
    void create_atExactShelfLifeBoundary_success() {
        StockLot lot = StockLot.builder()
                .productId(1L)
                .receivedDate(LocalDate.of(2026, 7, 11))
                .expiryDate(LocalDate.of(2026, 7, 16))
                .quantity(10)
                .productMinShelfLife(5)
                .daysUntilExpiry(5)
                .build();

        assertThat(lot.getStatus()).isEqualTo(LotStatus.AVAILABLE);
    }

    @Test
    @DisplayName("잔여 유통기한이 최소 유통기한보다 짧으면 INVALID_EXPIRE_DATE 예외가 발생한다")
    void create_withInsufficientShelfLife_throws() {
        assertThatThrownBy(() -> StockLot.builder()
                .productId(1L)
                .receivedDate(LocalDate.of(2026, 7, 11))
                .expiryDate(LocalDate.of(2026, 7, 14))
                .quantity(10)
                .productMinShelfLife(5)
                .daysUntilExpiry(3)
                .build())
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getErrorCode())
                .isEqualTo(ErrorCode.INVALID_EXPIRE_DATE);
    }
}
