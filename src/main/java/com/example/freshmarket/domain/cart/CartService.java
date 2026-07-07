package com.example.freshmarket.domain.cart;

import com.example.freshmarket.domain.member.Member;

public interface CartService {

    // F1 회원가입: 1인 1카트 생성
    Cart createForMember(Member member);
}
