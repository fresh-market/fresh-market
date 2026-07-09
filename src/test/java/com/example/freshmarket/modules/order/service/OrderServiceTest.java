package com.example.freshmarket.modules.order.service;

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
import com.example.freshmarket.modules.orderstatushistory.repository.OrderStatusHistoryRepository;
import com.example.freshmarket.modules.payment.domain.PaymentMethod;
import com.example.freshmarket.modules.payment.domain.PaymentStatus;
import com.example.freshmarket.modules.payment.repository.PaymentRepository;
import com.example.freshmarket.modules.product.domain.Category;
import com.example.freshmarket.modules.product.domain.Product;
import com.example.freshmarket.modules.product.domain.SaleStatus;
import com.example.freshmarket.modules.product.domain.StorageType;
import com.example.freshmarket.modules.product.domain.Supplier;
import com.example.freshmarket.modules.product.repository.ProductRepository;
import com.example.freshmarket.modules.stock.domain.StockLot;
import com.example.freshmarket.modules.stock.domain.StockLotStatus;
import com.example.freshmarket.modules.stock.repository.StockLotRepository;
import com.example.freshmarket.modules.stockallocation.repository.StockAllocationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private MemberRepository memberRepository;
    @Mock private CartRepository cartRepository;
    @Mock private CartItemRepository cartItemRepository;
    @Mock private ProductRepository productRepository;
    @Mock private AddressRepository addressRepository;
    @Mock private OrderRepository orderRepository;
    @Mock private OrderItemRepository orderItemRepository;
    @Mock private StockLotRepository stockLotRepository;
    @Mock private StockAllocationRepository stockAllocationRepository;
    @Mock private OrderStatusHistoryRepository orderStatusHistoryRepository;
    @Mock private PaymentRepository paymentRepository;

    @InjectMocks
    private OrderService orderService;

    // member-api 병합 후 Member는 register()/block()/withdraw() 같은 도메인 메서드가 없는
    // builder 전용 엔티티가 됐다. 회원 상태 전이는 아직 회원 담당 쪽에 없으므로,
    // 테스트에서는 id와 마찬가지로 status도 ReflectionTestUtils로 직접 주입한다.
    private Member createMember(Long id, MemberStatus status) {
        Member member = Member.builder()
                .email("member" + id + "@example.com")
                .passwordHash("password")
                .name("테스트회원" + id)
                .phone("01012345678")
                .memberGradeId(1L)
                .marketingAgreed(true)
                .build();
        ReflectionTestUtils.setField(member, "id", id);

        if (status != MemberStatus.ACTIVE) {
            ReflectionTestUtils.setField(member, "status", status);
        }

        return member;
    }

    private Cart createCart(Long id, Long memberId) {
        Cart cart = Cart.builder()
                .memberId(memberId)
                .build();
        ReflectionTestUtils.setField(cart, "id", id);
        return cart;
    }

    private CartItem createCartItem(Long id, Long cartId, Long productId, int qty) {
        CartItem cartItem = CartItem.builder()
                .cartId(cartId)
                .productId(productId)
                .qty(qty)
                .build();
        ReflectionTestUtils.setField(cartItem, "id", id);
        return cartItem;
    }

    private Address createAddress(Long id, Long memberId) {
        Address address = Address.builder()
                .memberId(memberId)
                .recipient("홍길동")
                .phone("01012345678")
                .zipcode("12345")
                .roadAddress("서울시 강남구 테헤란로")
                .detailAddress("101동 101호")
                .isDefault(true)
                .build();
        ReflectionTestUtils.setField(address, "id", id);
        return address;
    }

    private Product createProduct(Long id, int price, SaleStatus saleStatus) {
        Category category = Category.builder().name("테스트카테고리").build();
        ReflectionTestUtils.setField(category, "id", 1L);

        Supplier supplier = Supplier.builder().name("테스트공급처").build();
        ReflectionTestUtils.setField(supplier, "id", 1L);

        Product product = Product.builder()
                .productCode("P-" + id)
                .name("테스트상품" + id)
                .category(category)
                .supplier(supplier)
                .price(price)
                .saleStatus(saleStatus)
                .storageType(StorageType.COLD)
                .minShelfLifeDays(3)
                .description("테스트용 상품")
                .build();
        ReflectionTestUtils.setField(product, "id", id);
        return product;
    }

    private StockLot createStockLot(Long id, Long productId, int availableQty) {
        StockLot stockLot = StockLot.builder()
                .productId(productId)
                .receivedDate(LocalDate.now())
                .expiryDate(LocalDate.now().plusDays(7))
                .initialQty(availableQty)
                .availableQty(availableQty)
                .status(StockLotStatus.AVAILABLE)
                .build();
        ReflectionTestUtils.setField(stockLot, "id", id);
        return stockLot;
    }


    @Test
    void 주문_성공() {

        // given
        Member member = createMember(1L, MemberStatus.ACTIVE);
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));

        Cart cart = createCart(1L, 1L);
        when(cartRepository.findByMemberId(1L)).thenReturn(Optional.of(cart));

        Address address = createAddress(1L, 1L);
        when(addressRepository.findById(1L)).thenReturn(Optional.of(address));

        Product p1 = createProduct(1L, 1000, SaleStatus.ON_SALE);
        Product p2 = createProduct(2L, 2000, SaleStatus.ON_SALE);
        Product p3 = createProduct(3L, 3000, SaleStatus.ON_SALE);
        // OrderService는 N+1 방지를 위해 findById 대신 findAllById(productIds)를 한 번만 호출한다.
        when(productRepository.findAllById(any())).thenReturn(List.of(p1, p2, p3));

        CartItem ci1 = createCartItem(1L, 1L, 1L, 2);
        CartItem ci2 = createCartItem(1L, 1L, 2L, 5);
        CartItem ci3 = createCartItem(1L, 1L, 3L, 4);
        List<CartItem> cartItems = new ArrayList<>();
        cartItems.add(ci1);
        cartItems.add(ci2);
        cartItems.add(ci3);
        when(cartItemRepository.findAllByCartId(any())).thenReturn(cartItems);

        // orderRepository/orderItemRepository.save는 넘어온 인스턴스에 id만 채워서 그대로 리턴
        // (실제 JPA가 IDENTITY 저장 시 하는 동작을 흉내냄 - 넘긴 객체와 리턴된 객체가 같은 인스턴스여야 함)
        when(orderRepository.save(any())).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            ReflectionTestUtils.setField(o, "id", 100L);
            return o;
        });
        when(orderItemRepository.save(any())).thenAnswer(invocation -> {
            OrderItem oi = invocation.getArgument(0);
            ReflectionTestUtils.setField(oi, "id", 200L);
            return oi;
        });

        when(stockLotRepository.findAvailableLots(anyList())).thenReturn(List.of(
                createStockLot(1L, 1L, 10),
                createStockLot(2L, 2L, 10),
                createStockLot(3L, 3L, 10)
        ));

        OrderCreateRequest request = new OrderCreateRequest(1L, PaymentMethod.CARD);

        // when
        OrderCreateResponse response = orderService.createOrder(1L, request);

        // then
        assertThat(response.totalAmount()).isEqualTo(
                1000 * 2 + 2000 * 5 + 3000 * 4 + 3000);
        assertThat(response.status()).isEqualTo(OrderStatus.PAYMENT_PENDING);
        assertThat(response.paymentStatus()).isEqualTo(PaymentStatus.PENDING);
    }

}
