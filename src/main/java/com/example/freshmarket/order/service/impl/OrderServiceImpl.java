package com.example.freshmarket.order.service.impl;

import com.example.freshmarket.address.repository.AddressRepository;
import com.example.freshmarket.cart.Cart;
import com.example.freshmarket.cart.CartItem;
import com.example.freshmarket.cart.repository.CartItemRepository;
import com.example.freshmarket.cart.repository.CartRepository;
import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import com.example.freshmarket.order.dto.OrderCreateRequest;
import com.example.freshmarket.order.dto.OrderCreateResponse;
import com.example.freshmarket.order.repository.OrderRepository;
import com.example.freshmarket.order.service.OrderService;
import com.example.freshmarket.orderitem.repository.OrderItemRepository;
import com.example.freshmarket.orderstatushistory.repository.OrderStatusHistoryRepository;
import com.example.freshmarket.payment.repository.PaymentRepository;
import com.example.freshmarket.product.repository.ProductRepository;
import com.example.freshmarket.stock.repository.StockLotRepository;
import com.example.freshmarket.stockallocation.repository.StockAllocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final AddressRepository addressRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final StockLotRepository stockLotRepository;
    private final StockAllocationRepository stockAllocationRepository;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;
    private final PaymentRepository paymentRepository;

    @Override
    @Transactional
    public OrderCreateResponse createOrder(Long memberId, OrderCreateRequest request) {
        // Todo: F11 구현 예정
        // 1. cart/cart_item 조회, address 조회
        // 2. product 현재가/판매상태 확인 + 금액 계산
        // 3. orders, order_item 저장
        // 4. stock_lot FEFO 차감 + stock_allocation 기록
        // 5. order_status_history(PAYMENT_PENDING) 기록
        // 6. payment(PENDING) 생성
        // 7. cart_item 삭제

        throw new UnsupportedOperationException("구현 예정");
    }
}
