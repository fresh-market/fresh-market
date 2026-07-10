package com.example.freshmarket.modules.order.controller;

import com.example.freshmarket.common.response.SuccessResponse;
import com.example.freshmarket.modules.order.dto.OrderCreateRequest;
import com.example.freshmarket.modules.order.dto.OrderCreateResponse;
import com.example.freshmarket.modules.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // Todo: Security 구현 전까지 PathVariable로 memberId 받음
    @PostMapping("/{memberId}")
    public SuccessResponse<OrderCreateResponse> createOrder(@PathVariable Long memberId,
                                                             @RequestBody @Valid OrderCreateRequest request) {
        OrderCreateResponse response = orderService.createOrder(memberId, request);
        return SuccessResponse.of(response);
    }
}
