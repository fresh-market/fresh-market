package com.example.freshmarket.modules.cart.service;

import com.example.freshmarket.modules.cart.domain.Cart;
import com.example.freshmarket.modules.member.domain.Member;

public interface CartService {

    // F1 회원가입: 1인 1카트 생성
    Cart createForMember(Member member);
}
