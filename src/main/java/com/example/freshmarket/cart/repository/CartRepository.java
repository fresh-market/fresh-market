package com.example.freshmarket.cart.repository;

import com.example.freshmarket.cart.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// Todo: 장바구니 담당 팀원 개발 위해 order F11 개발용으로 임시 생성: merge할때 실제 코드로 합치시면 됩니다.
public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByMemberId(Long memberId);
}
