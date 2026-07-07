package com.example.freshmarket.domain.member;

public interface MemberService {

    // F1 회원가입
    MemberRegisterResponse register(MemberRegisterRequest request);
}
