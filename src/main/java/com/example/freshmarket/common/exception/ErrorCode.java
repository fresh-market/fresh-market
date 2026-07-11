package com.example.freshmarket.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 사용자입니다."),
    INVALID_PASSWORD(HttpStatus.BAD_REQUEST, "비밀번호가 일치하지 않습니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부에 에러가 발생했습니다."),
    NOT_FOUND(HttpStatus.NOT_FOUND, "요청하신 페이지나 API를 찾을 수 없습니다."),
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "입력값이 올바르지 않습니다."),
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "이미 사용 중인 이메일입니다."),
    DEFAULT_MEMBER_GRADE_NOT_FOUND(HttpStatus.INTERNAL_SERVER_ERROR, "기본 회원 등급을 찾을 수 없습니다."),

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

    // Address
    ADDRESS_NOT_FOUND(HttpStatus.BAD_REQUEST, "주소가 존재하지 않습니다."),

    // ADMIN
    ADMIN_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 관리자입니다."),
    NOT_SUPER_ADMIN(HttpStatus.BAD_REQUEST, "최고관리자가 아닙니다."),
    DUPLICATE_LOGIN_ID(HttpStatus.CONFLICT, "이미 존재하는 로그인 아이디입니다."),

    // User_Product
    INVALID_PARAMETER(HttpStatus.BAD_REQUEST, "필수 파라미터가 누락되었습니다."),
    CATEGORY_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 카테고리입니다."),
    SUPPLIER_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 공급처입니다."),

    // User_Product_QnA
    QNA_NOT_FOUND(HttpStatus.NOT_FOUND, "QnA를 찾을 수 없습니다."),
    QNA_SECRET_FORBIDDEN(HttpStatus.FORBIDDEN, "비밀글은 작성자만 열람할 수 있습니다."),
    QNA_ACCESS_DENIED(HttpStatus.FORBIDDEN, "본인이 작성한 QnA만 수정 및 삭제할 수 있습니다."),
    QNA_ALREADY_ANSWERED(HttpStatus.BAD_REQUEST, "답변이 완료된 QnA는 수정할 수 없습니다."),

    // User_Review
    REVIEW_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 리뷰입니다."),
    REVIEW_ALREADY_EXISTS(HttpStatus.CONFLICT, "이미 리뷰를 작성한 주문상품입니다."),
    REVIEW_ACCESS_DENIED(HttpStatus.FORBIDDEN, "본인이 작성한 리뷰만 접근할 수 있습니다."),
    ORDER_ITEM_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 주문상품입니다."),
    ORDER_ITEM_NOT_OWNED(HttpStatus.FORBIDDEN, "본인이 구매한 주문상품이 아닙니다."),

    // Admin_Product
    INVALID_SUPPLIER_NAME(HttpStatus.BAD_REQUEST, "해당 공급자를 찾을 수 없습니다."),
    INVALID_EXPIRE_DATE(HttpStatus.BAD_REQUEST, "입고된 물품의 유통기한이 최소유통기한보다 짧습니다."),

    ;

    private final HttpStatus httpStatus; // 400, 404, 500 등
    private final String message;
}
