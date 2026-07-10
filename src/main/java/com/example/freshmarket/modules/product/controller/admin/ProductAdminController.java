package com.example.freshmarket.modules.product.controller.admin;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.freshmarket.common.response.SuccessResponse;
import com.example.freshmarket.modules.product.dto.admin.ProductUpsertRequest;
import com.example.freshmarket.modules.product.service.admin.ProductAdminService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/product")
@RequiredArgsConstructor
public class ProductAdminController {

    private final ProductAdminService productService;

    @PostMapping
    public ResponseEntity<SuccessResponse<Void>> receiveProduct(
            @RequestBody @Valid ProductUpsertRequest productUpsertRequest) {

        productService.receiveProduct(productUpsertRequest);

        return ResponseEntity.ok(SuccessResponse.ok());
    }
}
