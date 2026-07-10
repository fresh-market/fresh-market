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
    INVALID_PARAMETER(HttpStatus.BAD_REQUEST, "필수 파라미터가 누락되었습니다."),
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

    // ADMIN (develop 병합분 - order-create에서는 아직 미사용)
    ADMIN_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 관리자입니다."),
    NOT_SUPER_ADMIN(HttpStatus.BAD_REQUEST, "최고관리자가 아닙니다."),
    DUPLICATE_LOGIN_ID(HttpStatus.CONFLICT, "이미 존재하는 로그인 아이디입니다."),

    // User_Product_QnA (develop 병합분 - order-create에서는 아직 미사용)
    QNA_NOT_FOUND(HttpStatus.NOT_FOUND, "QnA를 찾을 수 없습니다."),
    QNA_SECRET_FORBIDDEN(HttpStatus.FORBIDDEN, "비밀글은 작성자만 열람할 수 있습니다."),
    QNA_ACCESS_DENIED(HttpStatus.FORBIDDEN, "본인이 작성한 QnA만 수정 및 삭제할 수 있습니다."),
    QNA_ALREADY_ANSWERED(HttpStatus.BAD_REQUEST, "답변이 완료된 QnA는 수정할 수 없습니다."),

    // ORDER
    PAYMENT_NOT_PENDING(HttpStatus.BAD_REQUEST, "결제 대기중인 주문만 자동 취소 가능합니다."),
    ORDER_NOT_FOUND(HttpStatus.BAD_REQUEST, "주문정보를 찾을 수 없습니다."),

    // STOCKLOT
    STOCKLOT_NOT_FOUND(HttpStatus.BAD_REQUEST ,"로트를 찾을 수 없습니다"),

    // PAYMENT
    PAYMENT_NOT_FOUND(HttpStatus.BAD_REQUEST, "결제정보를 찾을 수 없습니다");

    private final HttpStatus httpStatus; // 400, 404, 500 등
    private final String message;
}
