package com.example.freshmarket.order.service;

import com.example.freshmarket.order.dto.OrderCreateRequest;
import com.example.freshmarket.order.dto.OrderCreateResponse;

public interface OrderService {

    // F11: 주문 생성 + 재고 차감(FEFO)
    OrderCreateResponse createOrder(Long memberId, OrderCreateRequest request);
}
