package com.example.freshmarket.modules.review.service.user;

import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import com.example.freshmarket.modules.member.domain.Member;
import com.example.freshmarket.modules.member.repository.MemberRepository;
import com.example.freshmarket.modules.order.domain.Order;
import com.example.freshmarket.modules.order.repository.OrderRepository;
import com.example.freshmarket.modules.orderitem.domain.OrderItem;
import com.example.freshmarket.modules.orderitem.repository.OrderItemRepository;
import com.example.freshmarket.modules.product.domain.Product;
import com.example.freshmarket.modules.product.repository.ProductRepository;
import com.example.freshmarket.modules.review.domain.Review;
import com.example.freshmarket.modules.review.dto.user.ReviewCreateRequest;
import com.example.freshmarket.modules.review.dto.user.ReviewCreateResponse;
import com.example.freshmarket.modules.review.dto.user.ReviewUpdateRequest;
import com.example.freshmarket.modules.review.repository.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private MemberRepository memberRepository;
    @Mock
    private OrderItemRepository orderItemRepository;
    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private ReviewService reviewService;

    private Member member;
    private Product product;
    private OrderItem orderItem;
    private Order order;

    @BeforeEach
    void setUp() {
        member = mock(Member.class);
        when(member.getId()).thenReturn(1L);
        when(member.getName()).thenReturn("홍길동");

        product = mock(Product.class);
        when(product.getId()).thenReturn(10L);
        when(product.getName()).thenReturn("연어");

        order = mock(Order.class);
        when(order.getMemberId()).thenReturn(1L);

        orderItem = mock(OrderItem.class);
        when(orderItem.getId()).thenReturn(100L);
        when(orderItem.getOrderId()).thenReturn(1000L);
    }

    @Test
    @DisplayName("리뷰 작성 성공")
    void createReview_success() {
        ReviewCreateRequest request = ReviewCreateRequest.builder()
                .productId(10L).orderItemId(100L).rating(5).title("제목").content("내용")
                .build();

        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(orderItemRepository.findById(100L)).thenReturn(Optional.of(orderItem));
        when(orderRepository.findById(1000L)).thenReturn(Optional.of(order));
        when(reviewRepository.existsByOrderItemId(100L)).thenReturn(false);

        Review savedReview = Review.builder()
                .productId(product.getId()).memberId(member.getId()).orderItemId(orderItem.getId())
                .rating(5).title("제목").content("내용").isPublic(true)
                .build();
        when(reviewRepository.save(any(Review.class))).thenReturn(savedReview);

        ReviewCreateResponse response = reviewService.createReview(1L, request);

        assertThat(response).isNotNull();
        verify(reviewRepository).save(any(Review.class));
    }

    @Test
    @DisplayName("이미 리뷰가 존재하는 주문상품이면 예외 발생")
    void createReview_alreadyExists() {
        ReviewCreateRequest request = ReviewCreateRequest.builder()
                .productId(10L).orderItemId(100L).rating(5).title("제목").content("내용")
                .build();

        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(orderItemRepository.findById(100L)).thenReturn(Optional.of(orderItem));
        when(orderRepository.findById(1000L)).thenReturn(Optional.of(order));
        when(reviewRepository.existsByOrderItemId(100L)).thenReturn(true);

        assertThatThrownBy(() -> reviewService.createReview(1L, request))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.REVIEW_ALREADY_EXISTS);

        verify(reviewRepository, never()).save(any());
    }

    @Test
    @DisplayName("본인이 구매한 주문상품이 아니면 예외 발생")
    void createReview_notOwned() {
        ReviewCreateRequest request = ReviewCreateRequest.builder()
                .productId(10L).orderItemId(100L).rating(5).title("제목").content("내용")
                .build();

        when(order.getMemberId()).thenReturn(999L);

        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(orderItemRepository.findById(100L)).thenReturn(Optional.of(orderItem));
        when(orderRepository.findById(1000L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> reviewService.createReview(1L, request))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.ORDER_ITEM_NOT_OWNED);

        verify(reviewRepository, never()).save(any());
    }

    @Test
    @DisplayName("존재하지 않는 리뷰 조회 시 예외 발생")
    void getReview_notFound() {
        when(reviewRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reviewService.getReview(1L))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.REVIEW_NOT_FOUND);
    }

    @Test
    @DisplayName("본인 리뷰가 아니면 수정 시 예외 발생")
    void updateReview_accessDenied() {
        ReviewUpdateRequest updateRequest = ReviewUpdateRequest.builder()
                .rating(4).title("수정제목").content("수정내용")
                .build();

        when(reviewRepository.findByIdAndMemberIdAndDeletedAtIsNull(1L, 1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> reviewService.updateReview(1L, 1L, updateRequest))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", ErrorCode.REVIEW_ACCESS_DENIED);
    }

    @Test
    @DisplayName("리뷰 수정 성공")
    void updateReview_success() {
        ReviewUpdateRequest updateRequest = ReviewUpdateRequest.builder()
                .rating(4).title("수정제목").content("수정내용")
                .build();

        Review review = Review.builder()
                .productId(product.getId()).memberId(member.getId()).orderItemId(orderItem.getId())
                .rating(5).title("원제목").content("원내용").isPublic(true)
                .build();

        when(reviewRepository.findByIdAndMemberIdAndDeletedAtIsNull(1L, 1L))
                .thenReturn(Optional.of(review));
        when(productRepository.findById(review.getProductId())).thenReturn(Optional.of(product));
        when(memberRepository.findById(review.getMemberId())).thenReturn(Optional.of(member));

        var response = reviewService.updateReview(1L, 1L, updateRequest);

        assertThat(response.getRating()).isEqualTo(4);
        assertThat(response.getTitle()).isEqualTo("수정제목");
    }

    @Test
    @DisplayName("리뷰 삭제 시 soft delete 처리")
    void deleteReview_success() {
        Review review = Review.builder()
                .productId(product.getId()).memberId(member.getId()).orderItemId(orderItem.getId())
                .rating(5).title("제목").content("내용").isPublic(true)
                .build();

        when(reviewRepository.findByIdAndMemberIdAndDeletedAtIsNull(1L, 1L))
                .thenReturn(Optional.of(review));

        reviewService.deleteReview(1L, 1L);

        assertThat(review.getDeletedAt()).isNotNull();
    }
}