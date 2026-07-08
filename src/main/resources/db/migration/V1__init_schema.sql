DROP TABLE IF EXISTS
    audit_log,
    notification,
    point_history,
    member_coupon,
    coupon,
    qna,
    review,
    shipment,
    refund,
    claim_item,
    claim,
    payment,
    order_status_history,
    stock_disposal,
    stock_allocation,
    order_item,
    orders,
    cart_item,
    cart,
    stock_lot,
    product_image,
    product,
    supplier,
    category,
    admin,
    address,
    member,
    member_grade,
    member_coupon_status_code,
    discount_type_code,
    shipment_status_code,
    claim_status_code,
    claim_type_code,
    payment_status_code,
    payment_method_code,
    order_item_status_code,
    order_status_code;

-- =====================================================================
-- 0. 코드 테이블 (확장/라벨 필요한 상태값. 단순 고정값은 각 테이블 VARCHAR + CHECK)
-- =====================================================================

CREATE TABLE order_status_code (
    code VARCHAR(30) NOT NULL,
    name VARCHAR(50) NOT NULL, -- 표시 라벨
    PRIMARY KEY (code)
); -- 주문 상태 코드
INSERT INTO order_status_code (code, name) VALUES
('PAYMENT_PENDING','결제 대기'),('PAID','결제 완료'),('PRODUCT_PREPARING','상품 준비중'),
('SHIPMENT_PREPARING','배송 준비중'),('SHIPPING','배송중'),('DELIVERED','배송 완료'),
('CONFIRMED','구매 확정'),('RETURN_REQUESTED','반품 요청'),('RETURNED','반품 완료'),
('EXCHANGE_REQUESTED','교환 요청'),('EXCHANGED','교환 완료'),('CANCELED','취소');

CREATE TABLE order_item_status_code (
    code VARCHAR(30) NOT NULL,
    name VARCHAR(50) NOT NULL, -- 표시 라벨
    PRIMARY KEY (code)
); -- 주문상품 상태 코드
INSERT INTO order_item_status_code (code, name) VALUES
('ORDERED','주문'),('CANCELED','취소'),('RETURN_REQ','반품 요청'),
('RETURNED','반품 완료'),('EXCHANGE_REQ','교환 요청'),('EXCHANGED','교환 완료');

CREATE TABLE payment_method_code (
    code VARCHAR(30) NOT NULL,
    name VARCHAR(50) NOT NULL, -- 표시 라벨
    PRIMARY KEY (code)
); -- 결제 수단 코드
INSERT INTO payment_method_code (code, name) VALUES
('CARD','카드'),('TRANSFER','계좌이체/무통장'),('EASY_PAY','간편결제');

CREATE TABLE payment_status_code (
    code VARCHAR(30) NOT NULL,
    name VARCHAR(50) NOT NULL, -- 표시 라벨
    PRIMARY KEY (code)
); -- 결제 상태 코드
INSERT INTO payment_status_code (code, name) VALUES
('PENDING','대기'),('PAID','결제 완료'),('FAILED','실패'),('CANCELED','취소'),('REFUNDED','환불 완료');

CREATE TABLE claim_type_code (
    code VARCHAR(30) NOT NULL,
    name VARCHAR(50) NOT NULL, -- 표시 라벨
    PRIMARY KEY (code)
); -- 클레임 유형 코드
INSERT INTO claim_type_code (code, name) VALUES
('CANCEL','취소'),('RETURN','반품'),('EXCHANGE','교환');

CREATE TABLE claim_status_code (
    code VARCHAR(30) NOT NULL,
    name VARCHAR(50) NOT NULL, -- 표시 라벨
    PRIMARY KEY (code)
); -- 클레임 상태 코드
INSERT INTO claim_status_code (code, name) VALUES
('REQUESTED','요청'),('APPROVED','승인'),('REJECTED','거절'),('COMPLETED','완료');

CREATE TABLE shipment_status_code (
    code VARCHAR(30) NOT NULL,
    name VARCHAR(50) NOT NULL, -- 표시 라벨
    PRIMARY KEY (code)
); -- 배송 상태 코드
INSERT INTO shipment_status_code (code, name) VALUES
('PREPARING','준비중'),('SHIPPING','배송/회수중'),('DELIVERED','배송/회수 완료');

CREATE TABLE discount_type_code (
    code VARCHAR(30) NOT NULL,
    name VARCHAR(50) NOT NULL, -- 표시 라벨
    PRIMARY KEY (code)
); -- 할인 유형 코드
INSERT INTO discount_type_code (code, name) VALUES
('AMOUNT','정액'),('RATE','정률');

CREATE TABLE member_coupon_status_code (
    code VARCHAR(30) NOT NULL,
    name VARCHAR(50) NOT NULL, -- 표시 라벨
    PRIMARY KEY (code)
); -- 회원 쿠폰 상태 코드
INSERT INTO member_coupon_status_code (code, name) VALUES
('ISSUED','발급'),('USED','사용'),('EXPIRED','만료');


-- =====================================================================
-- 1. 회원 / 권한
-- =====================================================================

CREATE TABLE member_grade (
    member_grade_id BIGINT       NOT NULL AUTO_INCREMENT,
    name            VARCHAR(50)  NOT NULL, -- 등급명 (기본/단골 등)
    discount_rate   DECIMAL(5,2) NOT NULL DEFAULT 0.00, -- 등급 할인율(%)
    promotion_rule  VARCHAR(255) NULL, -- 승급 기준
    is_default      BOOLEAN      NOT NULL DEFAULT TRUE, -- 회원가입 시 부여할 기본 등급 여부(정확히 1개여야 함)
    is_default_key  TINYINT GENERATED ALWAYS AS (CASE WHEN is_default THEN 1 ELSE NULL END), -- is_default=TRUE가 항상 1개임을 DB가 강제하기 위한 계산 컬럼
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (member_grade_id),
    UNIQUE KEY uk_member_grade_name (name),
    UNIQUE KEY uk_member_grade_single_default (is_default_key),
    CONSTRAINT chk_member_grade_discount_rate CHECK (discount_rate BETWEEN 0 AND 100)
); -- 회원 등급

CREATE TABLE member (
    member_id        BIGINT       NOT NULL AUTO_INCREMENT,
    email            VARCHAR(255) NOT NULL, -- 로그인 아이디(이메일, 원문-암호화 추후)
    password_hash    VARCHAR(255) NOT NULL, -- BCrypt 단방향 해시
    name             VARCHAR(50)  NOT NULL, -- 이름(원문, 암호화 추후 적용)
    phone            VARCHAR(20)  NOT NULL, -- 휴대전화(원문, 암호화 추후 적용)
    member_grade_id  BIGINT       NOT NULL,
    is_marketing_agreed BOOLEAN NOT NULL DEFAULT FALSE,
    status           VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',
    deleted_at       DATETIME     NULL, -- 소프트딜리트
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (member_id),
    CONSTRAINT chk_member_status CHECK (status IN ('ACTIVE','BLOCKED','WITHDRAWN')),
    UNIQUE KEY uk_member_email (email),
    CONSTRAINT fk_member_grade FOREIGN KEY (member_grade_id) REFERENCES member_grade (member_grade_id)
); -- 회원

CREATE TABLE address (
    address_id      BIGINT       NOT NULL AUTO_INCREMENT,
    member_id       BIGINT       NOT NULL,
    recipient       VARCHAR(50)  NOT NULL,
    phone           VARCHAR(20)  NOT NULL, -- 연락처(원문, 암호화 추후 적용)
    zipcode         VARCHAR(10)  NOT NULL,
    road_address    VARCHAR(255) NOT NULL, -- 도로명 주소
    detail_address  VARCHAR(255) NULL,
    is_default      BOOLEAN      NOT NULL DEFAULT FALSE, -- 기본 배송지
    is_default_key  BIGINT GENERATED ALWAYS AS (CASE WHEN is_default THEN member_id ELSE NULL END), -- 회원별로 is_default=TRUE가 최대 1개임을 DB가 강제하기 위한 계산 컬럼
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (address_id),
    UNIQUE KEY uk_address_single_default_per_member (is_default_key),
    CONSTRAINT fk_address_member FOREIGN KEY (member_id) REFERENCES member (member_id)
); -- 회원 배송지

CREATE TABLE admin (
    admin_id        BIGINT       NOT NULL AUTO_INCREMENT,
    login_id        VARCHAR(50)  NOT NULL,
    password_hash   VARCHAR(255) NOT NULL,
    name            VARCHAR(50)  NOT NULL,
    role            VARCHAR(30)  NOT NULL, -- RBAC 권한
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (admin_id),
    CONSTRAINT chk_admin_role CHECK (role IN ('SUPER_ADMIN','ADMIN')),
    UNIQUE KEY uk_admin_login_id (login_id)
); -- 관리자

-- =====================================================================
-- 2. 상품 / 재고
-- =====================================================================

CREATE TABLE category (
    category_id     BIGINT       NOT NULL AUTO_INCREMENT,
    parent_id       BIGINT       NULL, -- 상위 카테고리(확장용)
    name            VARCHAR(50)  NOT NULL, -- 해산물/육류/채소/과일
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (category_id),
    UNIQUE KEY uk_category_parent_name (parent_id, name),
    CONSTRAINT fk_category_parent FOREIGN KEY (parent_id) REFERENCES category (category_id)
); -- 카테고리

CREATE TABLE supplier (
    supplier_id     BIGINT       NOT NULL AUTO_INCREMENT,
    name            VARCHAR(100) NOT NULL, -- 공급처
    contact         VARCHAR(100) NULL,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (supplier_id),
    UNIQUE KEY uk_supplier_name (name)
); -- 공급처

CREATE TABLE product (
    product_id          BIGINT       NOT NULL AUTO_INCREMENT,
    product_code        VARCHAR(50)  NOT NULL, -- 자동생성 상품코드
    name                VARCHAR(255) NOT NULL,
    category_id         BIGINT       NOT NULL,
    supplier_id         BIGINT       NOT NULL,
    price               INT          NOT NULL, -- 판매가(0 이상)
    sale_status         VARCHAR(30)  NOT NULL DEFAULT 'ON_SALE',
    storage_type        VARCHAR(30)  NOT NULL, -- 실온/냉장/냉동
    min_shelf_life_days INT          NOT NULL DEFAULT 0, -- 판매 최소 잔여 유통기한 N
    description         TEXT         NULL,
    deleted_at          DATETIME     NULL, -- 소프트딜리트
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (product_id),
    CONSTRAINT chk_product_sale_status CHECK (sale_status IN ('ON_SALE','SOLD_OUT','OFF_SALE')),
    CONSTRAINT chk_product_storage_type CHECK (storage_type IN ('ROOM','COLD','FROZEN')),
    UNIQUE KEY uk_product_code (product_code),
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES category (category_id),
    CONSTRAINT fk_product_supplier FOREIGN KEY (supplier_id) REFERENCES supplier (supplier_id),
    CONSTRAINT chk_product_price CHECK (price >= 0),
    CONSTRAINT chk_product_shelf CHECK (min_shelf_life_days >= 0)
); -- 상품

CREATE TABLE product_image (
    product_image_id        BIGINT       NOT NULL AUTO_INCREMENT,
    product_id      BIGINT       NOT NULL,
    url             VARCHAR(500) NOT NULL,
    sort_order      INT          NOT NULL DEFAULT 0,
    is_main         BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (product_image_id),
    CONSTRAINT fk_image_product FOREIGN KEY (product_id) REFERENCES product (product_id)
); -- 상품 이미지

CREATE TABLE stock_lot (
    stock_lot_id          BIGINT       NOT NULL AUTO_INCREMENT,
    product_id      BIGINT       NOT NULL,
    received_date   DATE         NOT NULL, -- 입고일
    expiry_date     DATE         NOT NULL, -- 유통기한
    initial_qty     INT          NOT NULL, -- 입고수량
    available_qty   INT          NOT NULL, -- 가용재고
    status          VARCHAR(30)  NOT NULL DEFAULT 'AVAILABLE',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (stock_lot_id),
    CONSTRAINT chk_lot_status CHECK (status IN ('AVAILABLE','SOLD_OUT','DISPOSED')),
    -- FEFO 조회 최적화: 상품+상태별 유통기한 임박순
    CONSTRAINT fk_lot_product FOREIGN KEY (product_id) REFERENCES product (product_id),
    CONSTRAINT chk_lot_qty CHECK (available_qty >= 0 AND available_qty <= initial_qty),
    CONSTRAINT chk_lot_expiry_date CHECK (expiry_date >= received_date)
); -- 입고 로트(실재고 단위, 공급처는 product.supplier_id 기준)

-- =====================================================================
-- 3. 장바구니
-- =====================================================================

CREATE TABLE cart (
    cart_id         BIGINT       NOT NULL AUTO_INCREMENT,
    member_id       BIGINT       NOT NULL,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (cart_id),
    UNIQUE KEY uk_cart_member (member_id), -- 1인 1카트
    CONSTRAINT fk_cart_member FOREIGN KEY (member_id) REFERENCES member (member_id)
); -- 장바구니

CREATE TABLE cart_item (
    cart_item_id    BIGINT       NOT NULL AUTO_INCREMENT,
    cart_id         BIGINT       NOT NULL,
    product_id      BIGINT       NOT NULL,
    qty             INT          NOT NULL DEFAULT 1,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (cart_item_id),
    UNIQUE KEY uk_cart_product (cart_id, product_id), -- 동일상품 중복 방지
    CONSTRAINT fk_cartitem_cart FOREIGN KEY (cart_id) REFERENCES cart (cart_id),
    CONSTRAINT fk_cartitem_product FOREIGN KEY (product_id) REFERENCES product (product_id),
    CONSTRAINT chk_cartitem_qty CHECK (qty > 0)
); -- 장바구니 상품

-- =====================================================================
-- 4. 주문 / 결제
-- =====================================================================

CREATE TABLE orders (
    order_id        BIGINT       NOT NULL AUTO_INCREMENT,
    order_no        VARCHAR(30)  NOT NULL, -- 주문번호
    member_id       BIGINT       NOT NULL,
    status          VARCHAR(30)  NOT NULL DEFAULT 'PAYMENT_PENDING',
    product_amount  INT          NOT NULL, -- 총상품금액
    discount_amount INT          NOT NULL DEFAULT 0, -- 쿠폰+등급+포인트
    shipping_fee    INT          NOT NULL DEFAULT 0, -- 배송비
    total_amount    INT          NOT NULL, -- 최종결제금액
    earned_point    INT          NOT NULL DEFAULT 0, -- 적립예정포인트
    ship_recipient  VARCHAR(50)  NOT NULL, -- 배송지 스냅샷
    ship_phone      VARCHAR(20)  NOT NULL, -- 연락처(원문, 암호화 추후 적용)
    ship_zipcode    VARCHAR(10)  NOT NULL,
    ship_address    VARCHAR(500) NOT NULL,
    ship_message    VARCHAR(255) NULL,
    ordered_at      DATETIME     NOT NULL, -- 주문 접수 시각(서버 애플리케이션이 기록)
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (order_id),
    CONSTRAINT fk_order_status FOREIGN KEY (status) REFERENCES order_status_code (code),
    UNIQUE KEY uk_order_no (order_no),
    CONSTRAINT fk_order_member FOREIGN KEY (member_id) REFERENCES member (member_id),
    CONSTRAINT chk_order_amounts CHECK (product_amount >= 0 AND discount_amount >= 0 AND shipping_fee >= 0 AND total_amount >= 0 AND earned_point >= 0)
); -- 주문(헤더)

CREATE TABLE order_item (
    order_item_id   BIGINT       NOT NULL AUTO_INCREMENT,
    order_id        BIGINT       NOT NULL,
    product_id      BIGINT       NOT NULL,
    name_snapshot   VARCHAR(255) NOT NULL, -- 주문시점 상품명
    unit_price      INT          NOT NULL, -- 주문시점 가격
    qty             INT          NOT NULL,
    item_status     VARCHAR(30)  NOT NULL DEFAULT 'ORDERED',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (order_item_id),
    CONSTRAINT fk_orderitem_status FOREIGN KEY (item_status) REFERENCES order_item_status_code (code),
    UNIQUE KEY uk_order_product (order_id, product_id), -- 동일 상품 중복 라인 방지
    CONSTRAINT fk_orderitem_order FOREIGN KEY (order_id) REFERENCES orders (order_id),
    CONSTRAINT fk_orderitem_product FOREIGN KEY (product_id) REFERENCES product (product_id),
    CONSTRAINT chk_orderitem_qty CHECK (qty > 0)
); -- 주문 상품

CREATE TABLE stock_allocation (
    stock_allocation_id   BIGINT       NOT NULL AUTO_INCREMENT,
    order_item_id   BIGINT       NOT NULL,
    stock_lot_id          BIGINT       NOT NULL,
    qty             INT          NOT NULL, -- FEFO 차감 수량
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (stock_allocation_id),
    CONSTRAINT fk_alloc_orderitem FOREIGN KEY (order_item_id) REFERENCES order_item (order_item_id),
    CONSTRAINT fk_alloc_lot FOREIGN KEY (stock_lot_id) REFERENCES stock_lot (stock_lot_id),
    CONSTRAINT chk_alloc_qty CHECK (qty > 0)
); -- 주문상품-로트 할당(차감 이력)

CREATE TABLE stock_disposal (
    stock_disposal_id     BIGINT       NOT NULL AUTO_INCREMENT,
    product_id      BIGINT       NOT NULL,
    stock_lot_id          BIGINT       NULL,
    admin_id        BIGINT       NOT NULL,
    qty             INT          NOT NULL, -- 폐기수량
    reason          VARCHAR(30)  NOT NULL, -- RETURNED=반품/교환 회수품 폐기(신선식품 기본)
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (stock_disposal_id),
    CONSTRAINT chk_disposal_reason CHECK (reason IN ('EXPIRED','DAMAGED','RETURNED')),
    CONSTRAINT fk_disposal_product FOREIGN KEY (product_id) REFERENCES product (product_id),
    CONSTRAINT fk_disposal_lot FOREIGN KEY (stock_lot_id) REFERENCES stock_lot (stock_lot_id),
    CONSTRAINT fk_disposal_admin FOREIGN KEY (admin_id) REFERENCES admin (admin_id),
    CONSTRAINT chk_disposal_qty CHECK (qty > 0)
); -- 폐기 이력

CREATE TABLE order_status_history (
    order_status_history_id      BIGINT       NOT NULL AUTO_INCREMENT,
    order_id        BIGINT       NOT NULL,
    from_status     VARCHAR(30)  NULL,
    to_status       VARCHAR(30)  NOT NULL,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (order_status_history_id),
    CONSTRAINT fk_history_from_status FOREIGN KEY (from_status) REFERENCES order_status_code (code),
    CONSTRAINT fk_history_to_status FOREIGN KEY (to_status) REFERENCES order_status_code (code),
    CONSTRAINT fk_history_order FOREIGN KEY (order_id) REFERENCES orders (order_id)
); -- 주문 상태 이력

CREATE TABLE payment (
    payment_id      BIGINT       NOT NULL AUTO_INCREMENT,
    order_id        BIGINT       NOT NULL,
    method          VARCHAR(30)  NOT NULL,
    amount          INT          NOT NULL,
    status          VARCHAR(30)  NOT NULL DEFAULT 'PENDING',
    pg_tid          VARCHAR(100) NULL, -- PG 거래번호(중복 콜백 멱등성 보장용)
    payment_due_dt  DATETIME     NULL, -- 입금기한 = 주문+24h (무통장입금만 사용, 그 외 NULL)
    paid_at         DATETIME     NULL, -- 결제 완료 시각(서버 애플리케이션이 기록)
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (payment_id),
    CONSTRAINT fk_payment_method FOREIGN KEY (method) REFERENCES payment_method_code (code),
    CONSTRAINT fk_payment_status FOREIGN KEY (status) REFERENCES payment_status_code (code),
    UNIQUE KEY uk_payment_order (order_id),
    UNIQUE KEY uk_payment_pg_tid (pg_tid),
    CONSTRAINT fk_payment_order FOREIGN KEY (order_id) REFERENCES orders (order_id),
    CONSTRAINT chk_payment_amount CHECK (amount > 0)
); -- 결제

-- =====================================================================
-- 5. 클레임 (취소 / 반품 / 교환)
-- =====================================================================

CREATE TABLE claim (
    claim_id        BIGINT       NOT NULL AUTO_INCREMENT,
    order_id        BIGINT       NOT NULL,
    type            VARCHAR(30)  NOT NULL,
    status          VARCHAR(30)  NOT NULL DEFAULT 'REQUESTED',
    reason_type     VARCHAR(30)  NULL,
    reason          VARCHAR(500) NULL,
    processed_by    BIGINT       NULL, -- admin (NULL=시스템 자동)
    processed_at    DATETIME     NULL,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (claim_id),
    CONSTRAINT fk_claim_type FOREIGN KEY (type) REFERENCES claim_type_code (code),
    CONSTRAINT fk_claim_status FOREIGN KEY (status) REFERENCES claim_status_code (code),
    CONSTRAINT chk_claim_reason_type CHECK (reason_type IS NULL OR reason_type IN ('CHANGE_OF_MIND','DEFECT')),
    CONSTRAINT fk_claim_order FOREIGN KEY (order_id) REFERENCES orders (order_id),
    CONSTRAINT fk_claim_admin FOREIGN KEY (processed_by) REFERENCES admin (admin_id)
); -- 클레임(취소/반품/교환)

CREATE TABLE claim_item (
    claim_item_id   BIGINT       NOT NULL AUTO_INCREMENT,
    claim_id        BIGINT       NOT NULL,
    order_item_id   BIGINT       NOT NULL,
    qty             INT          NOT NULL, -- 부분 처리 수량
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (claim_item_id),
    UNIQUE KEY uk_claimitem_claim_orderitem (claim_id, order_item_id), -- '클레임 내 동일 항목 중복 방지'
    CONSTRAINT fk_claimitem_claim FOREIGN KEY (claim_id) REFERENCES claim (claim_id),
    CONSTRAINT fk_claimitem_orderitem FOREIGN KEY (order_item_id) REFERENCES order_item (order_item_id),
    CONSTRAINT chk_claimitem_qty CHECK (qty > 0)
); -- 클레임 대상 상품

CREATE TABLE refund (
    refund_id           BIGINT   NOT NULL AUTO_INCREMENT,
    claim_id            BIGINT   NOT NULL,
    payment_id          BIGINT   NOT NULL,
    amount              INT      NOT NULL, -- 환불액
    shipping_deduction  INT      NOT NULL DEFAULT 0, -- 단순변심 배송비 차감
    status              VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    refunded_at         DATETIME NULL,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (refund_id),
    CONSTRAINT chk_refund_status CHECK (status IN ('PENDING','DONE')),
    UNIQUE KEY uk_refund_claim (claim_id),
    CONSTRAINT fk_refund_claim FOREIGN KEY (claim_id) REFERENCES claim (claim_id),
    CONSTRAINT fk_refund_payment FOREIGN KEY (payment_id) REFERENCES payment (payment_id),
    CONSTRAINT chk_refund_amount CHECK (amount >= 0),
    CONSTRAINT chk_refund_shipping_deduction CHECK (shipping_deduction >= 0)
); -- 환불

CREATE TABLE shipment (
    shipment_id     BIGINT       NOT NULL AUTO_INCREMENT,
    order_id        BIGINT       NOT NULL,
    claim_id        BIGINT       NULL, -- 반품/교환 회수, 재배송 시 연결
    direction       VARCHAR(30)  NOT NULL DEFAULT 'OUTBOUND', -- OUTBOUND=출고/재배송(창고->고객), INBOUND=회수(고객->창고)
    carrier         VARCHAR(50)  NULL,
    tracking_no     VARCHAR(50)  NULL, -- 송장번호
    status          VARCHAR(30)  NOT NULL DEFAULT 'PREPARING', -- INBOUND는 회수준비/회수중/회수완료로 해석
    shipped_at      DATETIME     NULL,
    delivered_at    DATETIME     NULL,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (shipment_id),
    CONSTRAINT fk_shipment_status FOREIGN KEY (status) REFERENCES shipment_status_code (code),
    CONSTRAINT chk_shipment_direction CHECK (direction IN ('OUTBOUND','INBOUND')),
    CONSTRAINT fk_shipment_order FOREIGN KEY (order_id) REFERENCES orders (order_id),
    CONSTRAINT fk_shipment_claim FOREIGN KEY (claim_id) REFERENCES claim (claim_id),
    CONSTRAINT chk_shipment_delivered_at CHECK (delivered_at IS NULL OR shipped_at IS NULL OR delivered_at >= shipped_at)
); -- 배송(정방향 출고/재배송 + 역방향 회수)

-- =====================================================================
-- 6. 리뷰 / Q&A
-- =====================================================================

CREATE TABLE review (
    review_id       BIGINT       NOT NULL AUTO_INCREMENT,
    product_id      BIGINT       NOT NULL,
    member_id       BIGINT       NOT NULL,
    order_item_id   BIGINT       NOT NULL,
    rating          TINYINT      NOT NULL, -- 1~5
    title           VARCHAR(255) NULL,
    content         TEXT         NOT NULL,
    is_public       BOOLEAN      NOT NULL DEFAULT TRUE,
    deleted_at      DATETIME     NULL,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (review_id),
    UNIQUE KEY uk_review_orderitem (order_item_id), -- 구매 건당 1회
    CONSTRAINT fk_review_product FOREIGN KEY (product_id) REFERENCES product (product_id),
    CONSTRAINT fk_review_member FOREIGN KEY (member_id) REFERENCES member (member_id),
    CONSTRAINT fk_review_orderitem FOREIGN KEY (order_item_id) REFERENCES order_item (order_item_id),
    CONSTRAINT chk_review_rating CHECK (rating BETWEEN 1 AND 5)
); -- 상품 리뷰

CREATE TABLE qna (
    qna_id          BIGINT       NOT NULL AUTO_INCREMENT,
    product_id      BIGINT       NOT NULL,
    member_id       BIGINT       NOT NULL,
    title           VARCHAR(255) NOT NULL,
    question        TEXT         NOT NULL,
    answer          TEXT         NULL,
    answered_by     BIGINT       NULL, -- admin
    is_public       BOOLEAN      NOT NULL DEFAULT TRUE,
    status          VARCHAR(30)  NOT NULL DEFAULT 'WAITING',
    deleted_at      DATETIME     NULL,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (qna_id),
    CONSTRAINT chk_qna_status CHECK (status IN ('WAITING','ANSWERED')),
    CONSTRAINT fk_qna_product FOREIGN KEY (product_id) REFERENCES product (product_id),
    CONSTRAINT fk_qna_member FOREIGN KEY (member_id) REFERENCES member (member_id),
    CONSTRAINT fk_qna_admin FOREIGN KEY (answered_by) REFERENCES admin (admin_id)
); -- 상품 Q&A

-- =====================================================================
-- 7. 쿠폰 / 포인트
-- =====================================================================

CREATE TABLE coupon (
    coupon_id        BIGINT      NOT NULL AUTO_INCREMENT,
    name             VARCHAR(100) NOT NULL,
    discount_type    VARCHAR(30)  NOT NULL,
    discount_value   INT         NOT NULL,
    min_order_amount INT         NOT NULL DEFAULT 0, -- 사용조건
    target_grade_id  BIGINT      NULL, -- 대상 등급(NULL=전체)
    valid_from       DATE        NOT NULL,
    valid_to         DATE        NOT NULL,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (coupon_id),
    CONSTRAINT fk_coupon_discount_type FOREIGN KEY (discount_type) REFERENCES discount_type_code (code),
    CONSTRAINT fk_coupon_grade FOREIGN KEY (target_grade_id) REFERENCES member_grade (member_grade_id),
    CONSTRAINT chk_coupon_values CHECK (discount_value >= 0 AND min_order_amount >= 0),
    CONSTRAINT chk_coupon_valid_period CHECK (valid_from <= valid_to)
); -- 쿠폰 정의

CREATE TABLE member_coupon (
    member_coupon_id BIGINT      NOT NULL AUTO_INCREMENT,
    coupon_id        BIGINT      NOT NULL,
    member_id        BIGINT      NOT NULL,
    used_order_id    BIGINT      NULL,
    status           VARCHAR(30)  NOT NULL DEFAULT 'ISSUED',
    issued_at        DATETIME    NOT NULL, -- 쿠폰 발급 시각(서버 애플리케이션이 기록)
    used_at          DATETIME    NULL, -- 쿠폰 사용 시각(서버 애플리케이션이 기록)
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (member_coupon_id),
    CONSTRAINT fk_mc_status FOREIGN KEY (status) REFERENCES member_coupon_status_code (code),
    CONSTRAINT fk_mc_coupon FOREIGN KEY (coupon_id) REFERENCES coupon (coupon_id),
    CONSTRAINT fk_mc_member FOREIGN KEY (member_id) REFERENCES member (member_id),
    CONSTRAINT fk_mc_order FOREIGN KEY (used_order_id) REFERENCES orders (order_id)
); -- 발급 쿠폰(쿠폰함)

CREATE TABLE point_history (
    point_history_id        BIGINT       NOT NULL AUTO_INCREMENT,
    member_id       BIGINT       NOT NULL,
    order_id        BIGINT       NULL,
    type            VARCHAR(30)  NOT NULL,
    amount          INT          NOT NULL,
    balance         INT          NOT NULL, -- 잔액
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (point_history_id),
    CONSTRAINT chk_point_type CHECK (type IN ('EARN','USE','EXPIRE')),
    CONSTRAINT fk_point_member FOREIGN KEY (member_id) REFERENCES member (member_id),
    CONSTRAINT fk_point_order FOREIGN KEY (order_id) REFERENCES orders (order_id),
    CONSTRAINT chk_point_amount_balance CHECK (amount > 0 AND balance >= 0)
); -- 포인트 내역(원장)

-- =====================================================================
-- 8. 공통 (알림 / 감사 로그)
-- =====================================================================

CREATE TABLE notification (
    notification_id BIGINT       NOT NULL AUTO_INCREMENT,
    member_id       BIGINT       NOT NULL,
    channel         VARCHAR(30)  NOT NULL,
    type            VARCHAR(30)  NOT NULL,
    content         TEXT         NOT NULL,
    status          VARCHAR(30)  NOT NULL DEFAULT 'SENT',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (notification_id),
    CONSTRAINT chk_noti_channel CHECK (channel IN ('EMAIL','SMS','APP')),
    CONSTRAINT chk_noti_type CHECK (type IN ('QNA_ANSWER','ORDER_STATUS','SHIPPING','EXPIRY')),
    CONSTRAINT chk_noti_status CHECK (status IN ('SENT','FAILED','RETRY')),
    CONSTRAINT fk_noti_member FOREIGN KEY (member_id) REFERENCES member (member_id)
); -- 알림

CREATE TABLE audit_log (
    audit_log_id          BIGINT       NOT NULL AUTO_INCREMENT,
    admin_id        BIGINT       NOT NULL,
    action          VARCHAR(50)  NOT NULL, -- PRODUCT_DELETE/REFUND/GRADE_CHANGE 등
    target          VARCHAR(100) NULL,
    detail          TEXT         NULL,
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (audit_log_id),
    CONSTRAINT fk_audit_admin FOREIGN KEY (admin_id) REFERENCES admin (admin_id)
); -- 감사 로그
