package com.example.freshmarket.modules.member.service;

import com.example.freshmarket.modules.member.dto.request.MemberRegisterRequest;
import com.example.freshmarket.modules.member.dto.response.MemberRegisterResponse;

public interface MemberService {

    // F1 회원가입
    MemberRegisterResponse register(MemberRegisterRequest request);
}
