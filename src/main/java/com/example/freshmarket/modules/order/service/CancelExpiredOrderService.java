package com.example.freshmarket.modules.order.service;

import com.example.freshmarket.modules.order.domain.Order;
import com.example.freshmarket.modules.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CancelExpiredOrderService {

    private final OrderService orderService;
    private final OrderRepository orderRepository;

    public List<Order> cancelExpiredOrders() {

        List<Long> orderIds = orderRepository.findExpiredPendingOrderIds();
        List<Order> canceledOrders = new ArrayList<>();

        for (Long orderId : orderIds) {
            canceledOrders.add(orderService.cancelExpiredOrder(orderId));
        }

        return canceledOrders;
    }
}
