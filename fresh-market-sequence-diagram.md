# 비지니스 로직에 따른 DB 작업

# 신선식품 자사몰 시퀀스 다이어그램 (전체 플로우)

> 전체 업무 흐름(F1~F31)을 시퀀스 다이어그램으로 표현한다. 액터 → 서비스(App) → DB 테이블 간 호출 순서와 각 테이블에 발생하는 작업을 한눈에 파악하는 것이 목적이다.
> 

## 표기 규칙

- 메시지 끝의 **(R)** 읽기 , **(C)** 삽입 , **(U)** 수정 , **(D)** 삭제: 소프트딜리트는 (U)
- 음영 블록(`rect`)으로 묶인 구간은 **하나의 트랜잭션**(원자적 처리)
- 액터: `사용자` , `관리자` , `배치` , `PG`(결제대행)
- `App` = 애플리케이션/서비스 레이어

---

## 회원

### F1. 회원가입

```mermaid
sequenceDiagram
    actor 사용자
    participant App
    participant member
    participant member_grade
    participant cart
    사용자->>App: 회원가입 요청
    App->>member: 중복 확인 email/nickname (R)
    member-->>App: 결과
    App->>member_grade: 기본 등급 조회 (R)
    member_grade-->>App: grade_id
    App->>member: 회원 생성 (C)
    App->>cart: 1인 1카트 생성 (C)
    App-->>사용자: 가입 완료
```

### F2. 로그인

```mermaid
sequenceDiagram
    actor 사용자
    participant App
    participant member
    사용자->>App: email(아이디) + 비밀번호
    App->>member: 회원 조회 (R)
    member-->>App: 회원/해시/status
    App->>App: 비밀번호 검증 + status 확인
    App-->>사용자: 세션 발급 / 실패
```

### F3. 회원 탈퇴 (소프트딜리트)

```mermaid
sequenceDiagram
    actor 사용자
    participant App
    participant member
    사용자->>App: 탈퇴 요청
    App->>member: status=WITHDRAWN, deleted_at 기록 (U)
    Note over App,member: 주문, 결제 이력은 보존(미변경)
    App-->>사용자: 탈퇴 완료
```

### F4. 배송지 관리

```mermaid
sequenceDiagram
    actor 사용자
    participant App
    participant address
    사용자->>App: 배송지 추가/수정/삭제
    App->>address: 목록 조회 (R)
    address-->>App: 배송지들
    App->>address: 추가 (C)
    App->>address: 수정 / 기본배송지 변경 (U)
    App->>address: 삭제 (D)
    App-->>사용자: 처리 완료
```

---

## 상품 / 재고

### F5. 상품 등록 (관리자)

```mermaid
sequenceDiagram
    actor 관리자
    participant App
    participant category
    participant supplier
    participant product
    participant product_image
    participant audit_log
    관리자->>App: 상품 등록
    App->>category: 카테고리 조회 (R)
    App->>supplier: 공급처 조회 (R)
    App->>product: 상품 생성 (C)
    App->>product_image: 이미지 다건 등록 (C)
    App->>audit_log: 관리자 행위 기록 (C)
    App-->>관리자: 등록 완료
```

### F6. 입고 (로트 등록)

```mermaid
sequenceDiagram
    actor 관리자
    participant App
    participant product
    participant supplier
    participant stock_lot
    participant audit_log
    관리자->>App: 입고 등록(유통기한, 수량)
    rect rgb(130, 180, 240)
    App->>product: 대상 상품 확인 (R)
    App->>supplier: 공급처 확인 (R)
    App->>stock_lot: 입고분 로트 생성 (C)
    App->>product: 품절이면 ON_SALE 전환 (U)
    end
    App->>audit_log: 입고 기록 (C)
    App-->>관리자: 입고 완료
```

### F7. 상품 목록 조회

```mermaid
sequenceDiagram
    actor 사용자
    participant App
    participant product
    participant category
    participant stock_lot
    사용자->>App: 목록 요청(카테고리, 페이징)
    App->>category: 필터 조회 (R)
    App->>product: 상품 목록 (R)
    product-->>App: 상품 ID 목록
    App->>stock_lot: 적격재고 일괄 집계 IN+GROUP BY (R)
    Note over App,stock_lot: N+1 금지: 한 번에 집계
    stock_lot-->>App: 상품별 판매가능 수량
    App-->>사용자: 목록 + 재고 표시
```

### F8. 상품 상세 조회

```mermaid
sequenceDiagram
    actor 사용자
    participant App
    participant product
    participant product_image
    participant stock_lot
    participant review
    participant qna
    사용자->>App: 상세 요청
    App->>product: 상품 정보 (R)
    App->>product_image: 이미지 (R)
    App->>stock_lot: 적격재고 SUM (R)
    App->>review: 공개 리뷰 (R)
    App->>qna: 공개 Q&A (R)
    App-->>사용자: 상세 페이지
```

### F9. 폐기 처리

```mermaid
sequenceDiagram
    actor 관리자
    participant App
    participant stock_lot
    participant stock_disposal
    participant audit_log
    관리자->>App: 폐기 처리(유통기한 경과 등)
    rect rgb(130, 180, 240)
    App->>stock_lot: 폐기 대상 로트 조회 (R)
    App->>stock_lot: available_qty 차감, status=DISPOSED (U)
    App->>stock_disposal: 폐기 이력 (C)
    end
    App->>audit_log: 폐기 기록 (C)
    App-->>관리자: 폐기 완료
```

---

## 장바구니

### F10. 장바구니 담기/조회/수정/삭제

```mermaid
sequenceDiagram
    actor 사용자
    participant App
    participant cart
    participant cart_item
    participant product
    사용자->>App: 담기/조회/수정/삭제
    App->>cart: 카트 조회(없으면 생성) (R/C)
    App->>product: 가격, 판매상태 확인 (R)
    App->>cart_item: 담기(동일상품은 수량 U) (C)
    App->>cart_item: 목록 조회 (R)
    App->>cart_item: 수량 변경 (U)
    App->>cart_item: 삭제/비우기 (D)
    App-->>사용자: 장바구니 상태
```

---

## 주문 / 결제

### F11. 주문 생성 + 재고 차감(FEFO)

```mermaid
sequenceDiagram
    actor 사용자
    participant App
    participant cart_item
    participant product
    participant member_grade
    participant member_coupon
    participant point_history
    participant address
    participant orders
    participant order_item
    participant stock_lot
    participant stock_allocation
    participant order_status_history
    participant payment
    사용자->>App: 주문하기
    App->>cart_item: 주문 항목 (R)
    App->>product: 현재 가격, 상태 (R)
    App->>member_grade: 등급 할인율 (R)
    App->>member_coupon: 적용 쿠폰 (R)
    App->>point_history: 포인트 잔액 (R)
    App->>address: 배송지 (R)
    rect rgb(130, 180, 240)
    App->>orders: 주문 헤더(배송지 스냅샷, 금액) (C)
    App->>order_item: 주문 상품(가격 스냅샷) (C)
    App->>stock_lot: 적격 로트 FEFO 조회 + 락 (R)
    App->>stock_lot: available_qty 차감 (U)
    App->>stock_allocation: 로트 할당 기록 (C)
    App->>order_status_history: PAYMENT_PENDING 진입 (C)
    App->>payment: 결제 레코드 PENDING, 무통장이면 due=+24h (C)
    App->>member_coupon: 사용 처리 USED (U)
    App->>point_history: 포인트 사용 USE (C)
    App->>cart_item: 주문 항목 장바구니 제거 (D)
    end
    App-->>사용자: 결제 단계로
```

> 주문 시 재고 차감 + 할당기록은 한 트랜잭션. 무통장 입금 시차 동안 품절을 막기 위해 주문 시점에 재고를 확보한다.
> 

### F12. 결제 완료 (재고 차감 없음)

```mermaid
sequenceDiagram
    actor 사용자
    participant App
    participant PG
    participant payment
    participant orders
    participant order_status_history
    participant notification
    사용자->>App: 결제 시도(카드/간편/무통장)
    App->>PG: 승인 요청
    PG-->>App: 승인 결과
    rect rgb(130, 180, 240)
    App->>payment: status=PAID, paid_at, pg_tid (U)
    App->>orders: status=PAID (U)
    App->>order_status_history: 전이 기록 (C)
    end
    App->>notification: 결제완료 알림 (C)
    App-->>사용자: 결제 완료
```

> 재고는 주문 생성(F11)에서 이미 차감됨. F12는 결제 확정만 처리. pg_tid UNIQUE로 중복 콜백 멱등 처리.
> 

### F13. 입금기한 만료 자동취소 (배치)

```mermaid
sequenceDiagram
    actor 배치
    participant App
    participant payment
    participant orders
    participant stock_allocation
    participant stock_lot
    participant order_status_history
    participant notification
    배치->>App: 만료 스캔(주기 실행)
    App->>payment: PENDING & due<now 조회 (R)
    payment-->>App: 만료 결제건
    rect rgb(130, 180, 240)
    App->>stock_allocation: 차감 로트 역추적 (R)
    App->>stock_lot: 원래 로트로 available_qty 복원 (U)
    App->>payment: status=CANCELED (U)
    App->>orders: status=CANCELED (U)
    App->>order_status_history: changed_by=BATCH (C)
    end
    Note over App,stock_lot: 주문 시 차감분 복원, 입금 전이라 환불 없음
    App->>notification: 자동취소 안내(선택) (C)
```

---

## 배송 / 확정

### F14. 출고, 배송 (관리자)

```mermaid
sequenceDiagram
    actor 관리자
    participant App
    participant orders
    participant order_status_history
    participant shipment
    participant notification
    participant audit_log
    관리자->>App: 출고/송장 등록
    App->>orders: 준비중→배송준비→배송중 (U)
    App->>order_status_history: 각 전이 기록 (C)
    App->>shipment: 송장 등록 direction=OUTBOUND (C)
    App->>shipment: status, shipped_at (U)
    App->>notification: 배송 알림 (C)
    App->>audit_log: 관리자 처리 기록 (C)
    App-->>관리자: 처리 완료
```

### F15. 배송완료, 구매확정

구매확정은 **사용자가 직접** 누르거나, **배송완료 후 7일이 지나면 배치가 자동으로** 처리한다. 어느 경로든 확정 시 포인트 적립, 등급 평가가 동일하게 실행된다.

```mermaid
sequenceDiagram
    actor 사용자
    participant 배치
    participant App
    participant shipment
    participant orders
    participant order_status_history
    participant point_history
    participant member
    participant notification
    배치->>App: 배송완료 동기화(택배사 연동)
    App->>shipment: status=DELIVERED, delivered_at (U)
    App->>orders: status=DELIVERED (U)
    alt 사용자 직접 구매확정
        사용자->>App: 구매확정 버튼
    else 배송완료 7일 경과 자동확정
        배치->>App: 자동확정 스캔 DELIVERED & delivered_at + 7일 < now (R)
        App->>orders: 자동확정 대상 조회 (R)
    end
    rect rgb(130, 180, 240)
    App->>orders: status=CONFIRMED (U)
    App->>order_status_history: 전이 기록 (changed_by USER/BATCH) (C)
    App->>point_history: 구매확정 적립 EARN (C)
    App->>member: 등급 승급 평가 후 변경(선택) (U)
    end
    App->>notification: 확정/적립 알림 (C)
```

> 자동확정 배치는 `orders.status=DELIVERED` 이면서 `shipment.delivered_at + 7일 < now` 인 주문을 주기적으로 스캔해 CONFIRMED로 전이하며, 이력의 `changed_by`는 BATCH로 남는다.
> 

---

## 클레임 (취소 / 반품 / 교환)

### F16. 주문 취소: 자동 (상품준비중 이하, 회원)

```mermaid
sequenceDiagram
    actor 사용자
    participant App
    participant orders
    participant payment
    participant claim
    participant claim_item
    participant order_item
    participant order_status_history
    participant stock_allocation
    participant stock_lot
    participant refund
    participant member_coupon
    participant point_history
    participant notification
    사용자->>App: 주문 취소
    App->>orders: status 확인(준비중 이하?) (R)
    App->>payment: PAID 여부 (R)
    rect rgb(130, 180, 240)
    App->>claim: type=CANCEL, processed_by=NULL (C)
    App->>claim_item: 대상 주문상품 (C)
    App->>order_item: item_status=CANCELED (U)
    App->>orders: status=CANCELED (U)
    App->>order_status_history: changed_by=USER (C)
    App->>stock_allocation: 차감 로트 역추적 (R)
    App->>stock_lot: 원래 로트 복원 (U)
    App->>refund: 결제완료였다면 환불 생성 (C)
    App->>payment: status=REFUNDED/CANCELED (U)
    App->>member_coupon: 쿠폰 복원(선택) (U)
    App->>point_history: 포인트 환원/적립취소 (C)
    end
    App->>notification: 취소 완료 알림 (C)
```

### F17. 주문 취소: 수동 (배송준비 이후, 관리자)

```mermaid
sequenceDiagram
    actor 사용자
    participant 관리자
    participant App
    participant claim
    participant orders
    participant order_status_history
    participant stock_lot
    participant refund
    participant payment
    participant audit_log
    participant notification
    사용자->>관리자: 고객센터로 취소 요청
    관리자->>App: 취소 승인
    rect rgb(130, 180, 240)
    App->>claim: type=CANCEL, processed_by=admin (C)
    App->>orders: status=CANCELED (U)
    App->>order_status_history: changed_by=ADMIN (C)
    App->>stock_lot: 로트 복원 (U)
    App->>refund: 환불 생성 (C)
    App->>payment: 환불 반영 (U)
    end
    App->>audit_log: 관리자 취소 기록 (C)
    App->>notification: 취소 알림 (C)
```

### F18. 부분 반품

```mermaid
sequenceDiagram
    actor 사용자
    participant 관리자
    participant App
    participant claim
    participant claim_item
    participant order_item
    participant shipment
    participant stock_disposal
    participant refund
    participant payment
    participant orders
    participant notification
    사용자->>App: 특정 상품 반품 신청
    App->>claim: type=RETURN (C)
    App->>claim_item: 대상 상품+수량 (C)
    App->>order_item: item_status=RETURN_REQ (U)
    App->>shipment: 회수 배송 direction=INBOUND, claim_id (C)
    shipment-->>App: 회수 완료(고객→창고)
    App->>shipment: 회수 완료 처리 (U)
    관리자->>App: 검수, 승인
    rect rgb(130, 180, 240)
    App->>claim: APPROVED→COMPLETED (U)
    App->>order_item: item_status=RETURNED (U)
    App->>stock_disposal: 회수품 폐기 reason=RETURNED (C)
    App->>refund: 환불(배송비 차감) (C)
    App->>payment: 부분 환불 반영 (U)
    App->>orders: 전체반품이면 RETURNED (U)
    end
    App->>notification: 반품 처리 알림 (C)
```

> 신선식품은 회수품을 재판매하지 않으므로 원래 로트 복원이 아니라 폐기로 분기한다(예외적 재판매 시에만 재입고). 출고 전 취소(F16)는 반대로 로트 복원이다.
> 

### F19. 부분 교환

```mermaid
sequenceDiagram
    actor 사용자
    participant 관리자
    participant App
    participant claim
    participant claim_item
    participant order_item
    participant orders
    participant shipment
    participant stock_disposal
    participant stock_lot
    participant stock_allocation
    participant notification
    사용자->>App: 특정 상품 교환 신청
    App->>claim: type=EXCHANGE (C)
    App->>claim_item: 대상 상품+수량 (C)
    App->>order_item: item_status=EXCHANGE_REQ (U)
    App->>orders: 헤더 상태 재산출(가장 뒤처진 기준), 전체교환이면 EXCHANGE_REQUESTED (U)
    App->>shipment: 회수 배송 direction=INBOUND, claim_id (C)
    shipment-->>App: 회수 완료(고객→창고)
    App->>shipment: 회수 완료 처리 (U)
    관리자->>App: 검수, 승인, 재배송
    rect rgb(130, 180, 240)
    App->>claim: 승인 처리 (U)
    App->>stock_disposal: 회수품 폐기 reason=RETURNED (C)
    App->>stock_lot: 대체품 출고분 차감 (U)
    App->>stock_allocation: 대체품 신규 할당 (C)
    App->>shipment: 교환 재배송 direction=OUTBOUND, claim_id (C)
    App->>order_item: item_status=EXCHANGED (U)
    App->>orders: 헤더 상태 재산출, 전체교환이면 EXCHANGED (U)
    end
    App->>notification: 교환/재배송 알림 (C)
```

> 한 교환 클레임에 SHIPMENT가 회수(INBOUND) 1건 + 재배송(OUTBOUND) 1건으로 연결된다. 교환은 환불이 없고(REFUND 미생성) 대체품 재배송으로 대신한다.
> 

### F20. 환불 처리

```mermaid
sequenceDiagram
    actor 관리자
    participant App
    participant PG
    participant refund
    participant payment
    participant point_history
    participant notification
    관리자->>App: 환불 실행
    App->>refund: 환불 대상 조회 (R)
    App->>PG: 결제 취소/환불 요청
    PG-->>App: 환불 결과
    rect rgb(130, 180, 240)
    App->>refund: status=DONE, refunded_at (U)
    App->>payment: status=REFUNDED (U)
    App->>point_history: 포인트 조정(선택) (C)
    end
    App->>notification: 환불 완료 알림 (C)
```

---

## 부가 기능

### F21. 리뷰 작성

```mermaid
sequenceDiagram
    actor 사용자
    participant App
    participant order_item
    participant review
    사용자->>App: 리뷰 작성
    App->>order_item: 구매확정, 본인 확인 (R)
    App->>review: 중복 작성 확인 (R)
    App->>review: 리뷰 등록 (C)
    App->>review: 수정/삭제(deleted_at) (U)
    App-->>사용자: 처리 완료
```

### F22. Q&A 작성, 답변

```mermaid
sequenceDiagram
    actor 사용자
    participant 관리자
    participant App
    participant qna
    participant notification
    사용자->>App: 질문 등록
    App->>qna: 질문 생성 WAITING (C)
    관리자->>App: 답변 등록
    App->>qna: answer, status=ANSWERED (U)
    App->>notification: 답변 알림 (C)
```

### F23. 쿠폰 발급, 사용

```mermaid
sequenceDiagram
    actor 관리자
    actor 사용자
    participant App
    participant coupon
    participant member_coupon
    관리자->>App: 쿠폰 발급
    App->>coupon: 쿠폰 정의 조회 (R)
    App->>member_coupon: 회원에게 발급 ISSUED (C)
    사용자->>App: 주문 시 쿠폰 적용
    App->>member_coupon: 사용 처리 USED (U)
    Note over App,member_coupon: 사용은 F11/F12에 포함
```

### F24. 포인트 적립, 사용, 만료

```mermaid
sequenceDiagram
    actor 사용자
    participant 배치
    participant App
    participant point_history
    사용자->>App: 적립/사용 발생(주문, 확정)
    App->>point_history: EARN/USE 내역+잔액 (C)
    배치->>App: 만료 처리(주기)
    App->>point_history: EXPIRE 내역 (C)
    사용자->>App: 잔액 조회
    App->>point_history: 최신 balance (R)
```

### F25. 알림 발송

```mermaid
sequenceDiagram
    participant App
    participant notification
    participant 발송채널
    App->>notification: 알림 생성 (C)
    App->>발송채널: EMAIL/SMS/APP 전송
    발송채널-->>App: 전송 결과
    App->>notification: status=SENT/FAILED/RETRY (U)
```

---

## 관리자 (인증 / 관리)

### F26. 관리자 로그인 (Done)

```mermaid
sequenceDiagram
    actor 관리자
    participant App
    participant admin
    관리자->>App: login_id + 비밀번호
    App->>admin: login_id 조회 + 비밀번호 해시 검증 (R)
    admin-->>App: 관리자 정보(role)
    App-->>관리자: 로그인 성공(RBAC 권한 로드)
```

> 관리자 로그인은 회원(email 아이디)과 분리된 admin 테이블의 login_id를 사용한다.
> 

### F27. 관리자 계정 관리 (SUPER_ADMIN) (Done)

```mermaid
sequenceDiagram
    actor SUPER_ADMIN
    participant App
    participant admin
    participant audit_log
    SUPER_ADMIN->>App: 관리자 등록/권한변경/삭제
    App->>App: role=SUPER_ADMIN 권한 확인
    rect rgb(130, 180, 240)
    App->>admin: 계정 생성 / role 변경 / 삭제 (C/U/D)
    App->>audit_log: 권한변경/계정삭제 기록 (C)
    end
    App-->>SUPER_ADMIN: 처리 완료
```

> 권한변경, 계정삭제는 위험 행위라 audit_log에 기록한다. SUPER_ADMIN만 수행 가능(RBAC).
> 

### F28. 상품 수정 / 삭제 (관리자)

```mermaid
sequenceDiagram
    actor 관리자
    participant App
    participant product
    participant audit_log
    관리자->>App: 상품 수정 또는 삭제
    alt 수정
        App->>product: 가격/설명/판매상태 변경 (U)
    else 삭제
        rect rgb(130, 180, 240)
        App->>product: deleted_at 설정(소프트딜리트) (U)
        App->>audit_log: 상품삭제 기록 (C)
        end
    end
    App-->>관리자: 처리 완료
```

> 상품 삭제는 소프트딜리트(deleted_at)이며 위험 행위라 audit_log에 기록. 주문 이력의 스냅샷은 영향받지 않는다.
> 

### F29. 카테고리 / 공급처 관리 (관리자)

```mermaid
sequenceDiagram
    actor 관리자
    participant App
    participant category
    participant supplier
    관리자->>App: 카테고리/공급처 등록·수정·삭제
    App->>category: 등록/수정/삭제 (C/U/D)
    App->>supplier: 등록/수정/삭제 (C/U/D)
    App-->>관리자: 처리 완료
```

> 상품이 참조 중인 카테고리·공급처는 삭제 전 참조 여부를 확인한다(FK 제약).
> 

### F30. 회원 관리 (차단 / 등급변경, 관리자) (ing)

```mermaid
sequenceDiagram
    actor 관리자
    participant App
    participant member
    participant member_grade
    participant audit_log
    관리자->>App: 회원 차단 또는 등급 변경
    alt 차단
        App->>member: status=BLOCKED (U)
    else 등급 변경
        rect rgb(130, 180, 240)
        App->>member_grade: 대상 등급 확인 (R)
        App->>member: grade_id 변경 (U)
        App->>audit_log: 등급변경 기록 (C)
        end
    end
    App-->>관리자: 처리 완료
```

> 등급변경은 위험 행위라 audit_log에 기록. 차단(BLOCKED)은 로그인 시 F26에서 차단된다.
> 

### F31. 쿠폰 생성 (관리자)

```mermaid
sequenceDiagram
    actor 관리자
    participant App
    participant coupon
    관리자->>App: 쿠폰 정의 등록
    App->>coupon: 할인유형·값·조건·대상등급·유효기간 (C)
    App-->>관리자: 생성 완료(발급은 F23)
```

> COUPON은 쿠폰 정의(마스터)이며, 회원 발급·사용은 F23에서 처리한다.
> 

---

## 전체 흐름 개관 (주문 생애주기)

개별 플로우가 어떻게 이어지는지 상태 전이 관점의 큰 그림.

```mermaid
sequenceDiagram
    actor 사용자
    participant App
    participant 배치
    participant 관리자
    사용자->>App: F11 주문 생성 → PAYMENT_PENDING (재고 차감)
    alt 결제 성공
        사용자->>App: F12 결제 → PAID
        관리자->>App: F14 출고 → SHIPPING
        App->>App: F15 배송완료 → DELIVERED
        alt 사용자 직접 확정
            사용자->>App: F15 구매확정 → CONFIRMED (적립)
        else 7일 경과 자동확정
            배치->>App: F15 자동확정 → CONFIRMED (적립)
        end
    else 무통장 미입금 24h
        배치->>App: F13 자동취소 → CANCELED
    end
    opt 클레임 발생
        사용자->>App: F16~F19 취소/반품/교환
        관리자->>App: 승인 + F20 환불
    end
```

---

*본 다이어그램은 `신선식품*자사몰*데이터플로우.md`의 CRUD 매트릭스와 1:1 대응한다. 재고 비정규화(3단계) 도입 시 F6, F9, F12, F16, F18, F19와 자정 배치에` product(U)` 갱신 메시지가 추가된다.*