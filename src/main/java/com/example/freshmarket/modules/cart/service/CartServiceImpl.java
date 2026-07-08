package com.example.freshmarket.modules.cart.service;

import com.example.freshmarket.modules.cart.domain.Cart;
import com.example.freshmarket.modules.cart.repository.CartRepository;
import com.example.freshmarket.modules.member.domain.Member;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;

    @Override
    public Cart createForMember(Member member) {
        return cartRepository.save(Cart.builder().memberId(member.getId()).build());
    }
}
