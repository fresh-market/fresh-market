package com.example.freshmarket.domain.member;

import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import com.example.freshmarket.domain.cart.Cart;
import com.example.freshmarket.domain.cart.CartRepository;
import com.example.freshmarket.domain.membergrade.MemberGrade;
import com.example.freshmarket.domain.membergrade.MemberGradeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final MemberGradeRepository memberGradeRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;

    // 회원가입: 중복 확인 -> 기본 등급 조회 -> 회원 생성 -> 1인 1카트 생성
    @Transactional
    public MemberRegisterResponse register(MemberRegisterRequest request) {
        if (memberRepository.existsByEmail(request.email())) {
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }

        MemberGrade defaultGrade = memberGradeRepository.findByName(MemberGrade.DEFAULT_GRADE_NAME)
                .orElseThrow(() -> new BusinessException(ErrorCode.DEFAULT_MEMBER_GRADE_NOT_FOUND));

        Member member = Member.builder()
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .name(request.name())
                .phone(request.phone())
                .memberGrade(defaultGrade)
                .marketingAgreed(request.marketingAgreed())
                .build();
        memberRepository.save(member);
        cartRepository.save(Cart.builder().member(member).build());

        return MemberRegisterResponse.from(member);
    }
}
