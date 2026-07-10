package com.example.freshmarket.modules.product.domain;

import java.time.LocalDate;

import com.example.freshmarket.common.entity.BaseMutableTimeEntity;
import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import com.example.freshmarket.utils.DUtil;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Table(name = "stock_lot")
@AttributeOverride(name = "id", column = @Column(name = "stock_lot_id"))
@Entity
@Getter
@ToString(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
public class StockLot extends BaseMutableTimeEntity {

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "received_date", nullable = false)
    private LocalDate receivedDate;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(name = "initial_qty", nullable = false)
    private Integer initialQty;

    @Column(name = "available_qty", nullable = false)
    private Integer availableQty;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private LotStatus status;

    @Builder
    public StockLot(Long productId, LocalDate receivedDate, LocalDate expiryDate, Integer quantity,
            Integer productMinShelfLife) {

        long daysUntilExpiry = DUtil.getDaysDifferenceFromNow(expiryDate);

        if (daysUntilExpiry < productMinShelfLife) {
            throw new BusinessException(ErrorCode.INVALID_EXPIRE_DATE);
        }

        this.productId = productId;
        this.receivedDate = receivedDate;
        this.expiryDate = expiryDate;

        this.initialQty = quantity;
        this.availableQty = quantity;
        this.status = LotStatus.AVAILABLE;
    }
}
