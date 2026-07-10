package com.example.freshmarket.modules.order.service;

import com.example.freshmarket.common.entity.BaseEntity;
import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import com.example.freshmarket.modules.address.domain.Address;
import com.example.freshmarket.modules.address.repository.AddressRepository;
import com.example.freshmarket.modules.cart.domain.Cart;
import com.example.freshmarket.modules.cart.domain.CartItem;
import com.example.freshmarket.modules.cart.repository.CartItemRepository;
import com.example.freshmarket.modules.cart.repository.CartRepository;
import com.example.freshmarket.modules.member.domain.Member;
import com.example.freshmarket.modules.member.domain.MemberStatus;
import com.example.freshmarket.modules.member.repository.MemberRepository;
import com.example.freshmarket.modules.order.domain.Order;
import com.example.freshmarket.modules.order.domain.OrderStatus;
import com.example.freshmarket.modules.order.dto.OrderCreateRequest;
import com.example.freshmarket.modules.order.dto.OrderCreateResponse;
import com.example.freshmarket.modules.order.repository.OrderRepository;
import com.example.freshmarket.modules.orderitem.domain.OrderItem;
import com.example.freshmarket.modules.orderitem.repository.OrderItemRepository;
import com.example.freshmarket.modules.orderstatushistory.domain.OrderStatusHistory;
import com.example.freshmarket.modules.orderstatushistory.repository.OrderStatusHistoryRepository;
import com.example.freshmarket.modules.payment.domain.Payment;
import com.example.freshmarket.modules.payment.domain.PaymentMethod;
import com.example.freshmarket.modules.payment.domain.PaymentStatus;
import com.example.freshmarket.modules.payment.repository.PaymentRepository;
import com.example.freshmarket.modules.product.domain.Product;
import com.example.freshmarket.modules.product.domain.SaleStatus;
import com.example.freshmarket.modules.product.repository.ProductRepository;
import com.example.freshmarket.modules.stock.domain.StockLot;
import com.example.freshmarket.modules.stock.repository.StockLotRepository;
import com.example.freshmarket.modules.stockallocation.domain.StockAllocation;
import com.example.freshmarket.modules.stockallocation.repository.StockAllocationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class OrderService {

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

    // F11: 주문 생성 + 재고 차감(FEFO)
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

        /** [김현우] N+1 해결 방안
         *  핵심은 productRepository.findById()대신 productMap.get()을 사용하는 것
         *  DB왕복 시간보다 메모리 연산 시간이 훨씬 빠르다. (반복문 순회)
         *  ProductMap<Long id, Product product>을 만드는 과정
         *
         *  1. cartItems에서 productId만 추출해 List형태로 저장한다. (stream-map 사용)
         *  2. productRepository.findAllById(productIds)로 Products를 받아온다.
         *  3. Products의 원소에서 추출한 id을 key, products자신을 value로 Map에 저장한다.
         *  4. cartItems를 돌면서 map.get(cartItem.getProduct(id))를 통해 Product를 가져온다.
         *  5. null, productStatus 등의 검증을 수행한다.
         */

        List<Long> productIds = cartItems.stream()
                .map(CartItem::getProductId)
                .toList();

        List<Product> products = productRepository.findAllById(productIds);
        Map<Long, Product> productMap = new HashMap<>();
        for (Product product : products) {
            productMap.put(product.getId(), product);
        }

        for (CartItem cartItem : cartItems) {
            Product product = productMap.get(cartItem.getProductId());

            if (product == null) {
                throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
            }

            if (product.getSaleStatus() == SaleStatus.OFF_SALE) {
                throw new BusinessException(ErrorCode.PRODUCT_OFF_SALE);
            }

            if (product.getSaleStatus() == SaleStatus.SOLD_OUT) {
                throw new BusinessException(ErrorCode.PRODUCT_SOLD_OUT);
            }

            orderProducts.add(product);
            productAmount += product.getPrice() * cartItem.getQty();
        }

        int discountAmount = 0;
        int shippingFee = productAmount >= 50000 ? 0 : 3000;
        int totalAmount = productAmount + shippingFee - discountAmount;
        int earnedPoint = 0;

        Order order = Order.builder()
                // order_id가 발급되기 전이라 임시값. save() 직후 실제 주문번호로 덮어씀
                .orderNo("TEMP-" + System.nanoTime())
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

        // Todo: util 패키지에 분리
        // order_id가 이 시점에 발급되므로, 그걸로 사람이 읽을 수 있는 주문번호를 만들어 채운다.
        // order_id는 DB auto-increment라 별도 락 없이도 유일성이 보장됨
        String orderNo = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                + "-" + String.format("%06d", savedOrder.getId());
        savedOrder.assignOrderNo(orderNo);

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

        // changed_by/changed_at 컬럼이 V1에서 사라져서 누가/언제 바꿨는지는 상위 BaseImmutableTimeEntity의
        // created_at으로만 남는다 (orderstatushistory 리팩토링 참고)
        OrderStatusHistory history = OrderStatusHistory.builder()
                .orderId(order.getId())
                .fromStatus(null)
                .toStatus(OrderStatus.PAYMENT_PENDING)
                .build();

        orderStatusHistoryRepository.save(history);

        Payment payment = Payment.builder()
                .orderId(order.getId())
                .method(request.paymentMethod())
                .amount(totalAmount)
                .status(PaymentStatus.PENDING)
                .paymentDueDt(request.paymentMethod() == PaymentMethod.TRANSFER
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
                    .stockLotId(lot.getId())
                    .qty(decreasingQty)
                    .build();

            stockAllocationRepository.save(allocation);

            remaining -= decreasingQty;
        }

        if (remaining > 0) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_STOCK);
        }
    }

    @Transactional
    public Order cancelExpiredOrder(Long orderId) {

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

        List<OrderItem> orderItems = orderItemRepository.findAllByOrderId(orderId);
        List<Long> orderItemIds = orderItems.stream()
                        .map(OrderItem::getId)
                        .toList();

        List<StockAllocation> allocations = stockAllocationRepository.findAllByOrderItemIdIn(orderItemIds);

        List<Long> lotIds = allocations.stream()
                .map(StockAllocation::getStockLotId)
                .toList();

        List<StockLot> lots = stockLotRepository.findAllById(lotIds);

        // N+1 방지
        Map<Long, StockLot> lotMap = new HashMap<>();
        for (StockLot lot : lots) {
            lotMap.put(lot.getId(), lot);
        }

        for (StockAllocation allocation : allocations) {
            StockLot lot = lotMap.get(allocation.getStockLotId());
            if (lot == null) {
                throw new BusinessException(ErrorCode.STOCKLOT_NOT_FOUND);
            }
            lot.restoreAvailableQty(allocation.getQty());
        }

        stockAllocationRepository.deleteAll(allocations);

        orderStatusHistoryRepository.save(OrderStatusHistory.builder()
                .orderId(orderId)
                .fromStatus(order.getStatus())
                .toStatus(OrderStatus.CANCELED)
                .build());

        Payment payment = paymentRepository.findByOrderIdForUpdate(orderId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PAYMENT_NOT_FOUND));

        order.cancel();
        payment.cancel();

        // 1. 할당내역 조회
        // 2. 로트 복원
        // 3. 할당내역 삭제 (소프트 딜리트 없음)
        // 4. 주문 상태 pending -> cancel로 ㅕ변경
        // 5. 결제 상태 pending -> cancel로 변경
        // 5. orderStatusHistory 기록

        return order;
    }
}
