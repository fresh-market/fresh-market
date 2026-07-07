package com.example.freshmarket.domain.member;

import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import com.example.freshmarket.domain.cart.CartService;
import com.example.freshmarket.domain.membergrade.MemberGrade;
import com.example.freshmarket.domain.membergrade.MemberGradeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;
    private final MemberGradeService memberGradeService;
    private final CartService cartService;
    private final PasswordEncoder passwordEncoder;

    // F1 회원가입: 중복 확인 -> 기본 등급 조회 -> 회원 생성 -> 1인 1카트 생성
    @Override
    @Transactional
    public MemberRegisterResponse register(MemberRegisterRequest request) {
        if (memberRepository.existsByEmail(request.email())) {
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }

        MemberGrade defaultGrade = memberGradeService.getDefaultGrade();

        Member member = Member.builder()
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .name(request.name())
                .phone(request.phone())
                .memberGradeId(defaultGrade.getId())
                .marketingAgreed(request.marketingAgreed())
                .build();
        memberRepository.save(member);
        cartService.createForMember(member);

        return MemberRegisterResponse.from(member);
    }
}
