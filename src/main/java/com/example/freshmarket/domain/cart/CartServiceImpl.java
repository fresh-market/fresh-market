package com.example.freshmarket.domain.cart;

import com.example.freshmarket.domain.member.Member;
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
