package com.example.freshmarket.order.service.impl;

import com.example.freshmarket.address.Address;
import com.example.freshmarket.address.repository.AddressRepository;
import com.example.freshmarket.cart.Cart;
import com.example.freshmarket.cart.CartItem;
import com.example.freshmarket.cart.repository.CartItemRepository;
import com.example.freshmarket.cart.repository.CartRepository;
import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import com.example.freshmarket.member.Member;
import com.example.freshmarket.member.MemberStatus;
import com.example.freshmarket.member.repository.MemberRepository;
import com.example.freshmarket.order.ChangedBy;
import com.example.freshmarket.order.Order;
import com.example.freshmarket.order.dto.OrderCreateRequest;
import com.example.freshmarket.order.dto.OrderCreateResponse;
import com.example.freshmarket.order.repository.OrderRepository;
import com.example.freshmarket.order.service.OrderService;
import com.example.freshmarket.orderitem.OrderItem;
import com.example.freshmarket.orderitem.repository.OrderItemRepository;
import com.example.freshmarket.orderstatushistory.OrderStatus;
import com.example.freshmarket.orderstatushistory.OrderStatusHistory;
import com.example.freshmarket.orderstatushistory.repository.OrderStatusHistoryRepository;
import com.example.freshmarket.payment.Payment;
import com.example.freshmarket.payment.PaymentMethod;
import com.example.freshmarket.payment.PaymentStatus;
import com.example.freshmarket.payment.repository.PaymentRepository;
import com.example.freshmarket.product.Product;
import com.example.freshmarket.product.ProductSaleStatus;
import com.example.freshmarket.product.repository.ProductRepository;
import com.example.freshmarket.stock.StockLot;
import com.example.freshmarket.stock.repository.StockLotRepository;
import com.example.freshmarket.stockallocation.StockAllocation;
import com.example.freshmarket.stockallocation.repository.StockAllocationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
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
    private final MemberRepository memberRepository;

    @Override
    @Transactional
    public OrderCreateResponse createOrder(Long memberId, OrderCreateRequest request) {

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new BusinessException(ErrorCode.MEMBER_NOT_ACTIVE);
        }

        Cart cart = cartRepository.findByMemberId(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CART_NOT_FOUND));

        List<CartItem> cartItems = cartItemRepository.findAllByCartId(cart.getId());
        if (cartItems.isEmpty()) {
            throw new BusinessException(ErrorCode.EMPTY_CART);
        }

        Address address = addressRepository.findById(request.addressId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ADDRESS_NOT_FOUND));

        // 보안 상 다른 사람의 주소로 접근 시도했을 때
        // 다른 사람의 주소가 존재하는데 권한이 없어서 실패한건지 알 수 없도록 403대신 똑같이 404를 던진다.
        // 다만 개발자는 알아볼 수 있게 log를 추가로 남긴다.
        if (!Objects.equals(address.getMemberId(), memberId)) {
            log.warn("본인 소유가 아닌 주소 접근 시도. memberId={}, addressId={}", memberId, request.addressId());
            throw new BusinessException(ErrorCode.ADDRESS_NOT_FOUND);
        }


        List<Product> orderProducts = new ArrayList<>();

        int productAmount = 0;

        for (CartItem cartItem : cartItems) {
            Product product = productRepository.findById(cartItem.getProductId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));

            if (product.getSaleStatus() == ProductSaleStatus.OFF_SALE) {
                throw new BusinessException(ErrorCode.PRODUCT_OFF_SALE);
            }

            if (product.getSaleStatus() == ProductSaleStatus.SOLD_OUT) {
                throw new BusinessException(ErrorCode.PRODUCT_SOLD_OUT);
            }

            orderProducts.add(product);

            productAmount += product.getPrice() * cartItem.getQty();
        }

        // 임시 구현
        int discountAmount = 0;
        int shippingFee = productAmount >= 50000 ? 0 : 3000;
        int totalAmount = productAmount + shippingFee - discountAmount;
        int earnedPoint = 0;

        Order order = Order.builder()
                .orderNo("orderNo 임시생성")
                .memberId(memberId)
                .status(OrderStatus.PAYMENT_PENDING)
                .productAmount(productAmount)
                .discountAmount(discountAmount)
                .shippingFee(shippingFee)
                .totalAmount(totalAmount)
                .earnedPoint(earnedPoint)
                .shipRecipient(address.getRecipient())
                .shipPhone(address.getPhone())
                .shipZipcode(address.getZipcode())
                .shipAddress(address.getDetailAddress() == null
                        ? address.getRoadAddress()
                        : address.getRoadAddress() + address.getDetailAddress())
                .orderedAt(LocalDateTime.now())
                .build();

        Order savedOrder = orderRepository.save(order);

        for (int i = 0; i < cartItems.size(); i++) {
            CartItem cartItem = cartItems.get(i);
            Product product = orderProducts.get(i);

            OrderItem orderItem = OrderItem.builder()
                    .orderId(order.getId())
                    .productId(product.getId())
                    .nameSnapshot(product.getName())
                    .unitPrice(product.getPrice())
                    .qty(cartItem.getQty())
                    .build();
            OrderItem savedOrderItem = orderItemRepository.save(orderItem);

            allocateStock(savedOrderItem);
        }

        OrderStatusHistory history = OrderStatusHistory.builder()
                .orderId(order.getId())
                .fromStatus(null)
                .toStatus(OrderStatus.PAYMENT_PENDING)
                .changedBy(ChangedBy.USER)
                .changedAt(LocalDateTime.now())
                .build();

        orderStatusHistoryRepository.save(history);

        Payment payment = Payment.builder()
                .orderId(order.getId())
                .method(request.paymentMethod())
                .amount(totalAmount)
                .status(PaymentStatus.PENDING)
                .paymentDueAt(request.paymentMethod() == PaymentMethod.TRANSFER
                        ? LocalDateTime.now().plusHours(24)
                        : null)
                .build();

        paymentRepository.save(payment);

        cartItemRepository.deleteAll(cartItems);

        return OrderCreateResponse.from(order, payment);

    }

    private void allocateStock(OrderItem orderItem) {

        int remaining = orderItem.getQty();

        List<StockLot> lots = stockLotRepository.findAvailableLots(orderItem.getProductId());
        for (StockLot lot : lots) {

            if (remaining <= 0) break;

            int decreasingQty = Math.min(remaining, lot.getAvailableQty());
            lot.decreaseAvailableQty(decreasingQty);

            StockAllocation allocation = StockAllocation.builder()
                    .orderItemId(orderItem.getId())
                    .lotId(lot.getId())
                    .qty(decreasingQty)
                    .allocatedAt(LocalDateTime.now())
                    .build();

            stockAllocationRepository.save(allocation);

            remaining -= decreasingQty;
        }

        if (remaining > 0) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_STOCK);
        }
    }
}
