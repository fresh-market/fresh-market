package com.example.freshmarket.modules.review.dto.user;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class ReviewCreateRequest {

    @NotNull(message = "상품 ID는 필수입니다.")
    private Long productId;

    @NotNull(message = "주문상품 ID는 필수입니다.")
    private Long orderItemId;

    @NotNull(message = "평점은 필수입니다.")
    @Min(value = 1, message = "평점은 1점 이상이어야 합니다.")
    @Max(value = 5, message = "평점은 5점 이하이어야 합니다.")
    private Integer rating;

    private String title;

    @NotBlank(message = "내용은 필수입니다.")
    private String content;

    @Builder
    public ReviewCreateRequest(Long productId, Long orderItemId, Integer rating, String title, String content) {
        this.productId = productId;
        this.orderItemId = orderItemId;
        this.rating = rating;
        this.title = title;
        this.content = content;
    }

}
