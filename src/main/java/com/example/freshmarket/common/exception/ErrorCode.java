package com.example.freshmarket.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // 우리가 발생시킬 에러 종류들
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 사용자입니다."), INVALID_PASSWORD(
            HttpStatus.BAD_REQUEST, "비밀번호가 일치하지 않습니다."), INTERNAL_SERVER_ERROR(
                    HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부에 에러가 발생했습니다."), NOT_FOUND(
                            HttpStatus.NOT_FOUND, "요청하신 페이지나 API를 찾을 수 없습니다."),


    // Member
    MEMBER_NOT_ACTIVE(HttpStatus.BAD_REQUEST, "비정상적인 회원 상태입니다."),

    // Cart
    CART_NOT_FOUND(HttpStatus.NOT_FOUND, "장바구니가 존재하지 않습니다."),
    EMPTY_CART(HttpStatus.BAD_REQUEST, "장바구니가 비어 있습니다."),

    // Product
    PRODUCT_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 상품입니다."),
    PRODUCT_OFF_SALE(HttpStatus.BAD_REQUEST, "판매 중지된 상품입니다."),
    PRODUCT_SOLD_OUT(HttpStatus.BAD_REQUEST, "품절된 상품입니다."),

    // Stock
    INSUFFICIENT_STOCK(HttpStatus.BAD_REQUEST, "재고가 부족합니다."),

    ADDRESS_NOT_FOUND(HttpStatus.BAD_REQUEST, "주소가 존재하지 않습니다.");

    private final HttpStatus httpStatus; // 400, 404, 500 등
    private final String message;
}
