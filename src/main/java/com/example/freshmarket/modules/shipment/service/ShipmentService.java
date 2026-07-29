package com.example.freshmarket.modules.shipment.service;

import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import com.example.freshmarket.modules.auditlog.AuditLog;
import com.example.freshmarket.modules.auditlog.AuditLogRepository;
import com.example.freshmarket.modules.order.domain.Order;
import com.example.freshmarket.modules.order.domain.OrderStatus;
import com.example.freshmarket.modules.order.repository.OrderRepository;
import com.example.freshmarket.modules.orderstatushistory.domain.OrderStatusHistory;
import com.example.freshmarket.modules.orderstatushistory.repository.OrderStatusHistoryRepository;
import com.example.freshmarket.modules.payment.domain.Payment;
import com.example.freshmarket.modules.payment.domain.PaymentStatus;
import com.example.freshmarket.modules.payment.repository.PaymentRepository;
import com.example.freshmarket.modules.shipment.domain.Shipment;
import com.example.freshmarket.modules.shipment.dto.ShipmentResponse;
import com.example.freshmarket.modules.shipment.dto.ShippingRequest;
import com.example.freshmarket.modules.shipment.repository.ShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final OrderRepository orderRepository;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;
    private final PaymentRepository paymentRepository;
    private final AuditLogRepository auditLogRepository;

    // 관리자가 주문 목록에서 수동으로 "출고 준비 등록"을 누를 때 호출.
    // 결제가 완료된 주문에 대해서만 출고 준비를 등록할 수 있다.
    @Transactional
    public ShipmentResponse createShipment(Long adminId, Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

        Payment payment = paymentRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.PAYMENT_NOT_COMPLETED));

        if (payment.getStatus() != PaymentStatus.PAID) {
            throw new BusinessException(ErrorCode.PAYMENT_NOT_COMPLETED);
        }

        Shipment shipment = Shipment.builder()
                .orderId(order.getId())
                .build();

        shipmentRepository.save(shipment);

        changeOrderStatus(order, OrderStatus.SHIPMENT_PREPARING);

        auditLogRepository.save(AuditLog.create(adminId, "출고 준비 등록", "주문ID: " + orderId, null));

        return ShipmentResponse.from(shipment);
    }

    @Transactional
    public ShipmentResponse markAsShipped(Long adminId, Long shipmentId, ShippingRequest request) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SHIPMENT_NOT_FOUND));

        shipment.markAsShipped(request);

        Order order = orderRepository.findById(shipment.getOrderId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

        changeOrderStatus(order, OrderStatus.SHIPPING);

        auditLogRepository.save(AuditLog.create(adminId, "배송 시작", "배송ID: " + shipmentId, null));

        return ShipmentResponse.from(shipment);
    }

    @Transactional
    public ShipmentResponse markAsDelivered(Long adminId, Long shipmentId) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SHIPMENT_NOT_FOUND));

        // Todo: 택배사 API와 연동?
        shipment.markAsDelivered();

        Order order = orderRepository.findById(shipment.getOrderId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

        changeOrderStatus(order, OrderStatus.DELIVERED);

        auditLogRepository.save(AuditLog.create(adminId, "배송 완료", "배송ID: " + shipmentId, null));

        return ShipmentResponse.from(shipment);
    }

    // 주문 상태를 전이하고, 시퀀스 다이어그램(F14/F15) 기준대로 order_status_history에 전이 기록을 남긴다.
    private void changeOrderStatus(Order order, OrderStatus toStatus) {
        OrderStatus fromStatus = order.getStatus();
        order.changeStatus(toStatus);

        orderStatusHistoryRepository.save(OrderStatusHistory.builder()
                .orderId(order.getId())
                .fromStatus(fromStatus)
                .toStatus(toStatus)
                .build());
    }
}
