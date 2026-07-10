package com.example.freshmarket.modules.product.service.admin;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import com.example.freshmarket.modules.product.domain.Product;
import com.example.freshmarket.modules.product.domain.StockLot;
import com.example.freshmarket.modules.product.domain.Supplier;
import com.example.freshmarket.modules.product.dto.admin.ProductUpsertRequest;
import com.example.freshmarket.modules.product.repository.CategoryRepository;
import com.example.freshmarket.modules.product.repository.ProductRepository;
import com.example.freshmarket.modules.product.repository.StockLotRepository;
import com.example.freshmarket.modules.product.repository.SupplierRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductAdminService {

    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final CategoryRepository categoryRepository;
    private final StockLotRepository stockLotRepository;

    @Transactional
    public void receiveProduct(ProductUpsertRequest productUpsertRequest) {
        Supplier supplier = supplierRepository.findByName(productUpsertRequest.supplierName())
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_SUPPLIER_NAME));

        Product product = productRepository
                .findByNameAndSupplierId(productUpsertRequest.productName(), supplier.getId())
                .map(existingProduct -> {
                    return existingProduct;
                }).orElseGet(() -> {
                    return productUpsertRequest.toEntity(supplier.getId(),
                            categoryRepository.findIdByName(productUpsertRequest.category()));
                });

        productRepository.save(product);

        StockLot newLot = StockLot.builder()
                .productId(product.getId())
                .receivedDate(LocalDate.now())
                .expiryDate(productUpsertRequest.expirationDate())
                .initialQty(productUpsertRequest.quantity())
                .availableQty(productUpsertRequest.quantity())
                // .lotCode(generateLotCode())
                .build();

        stockLotRepository.save(newLot);
    }
}
