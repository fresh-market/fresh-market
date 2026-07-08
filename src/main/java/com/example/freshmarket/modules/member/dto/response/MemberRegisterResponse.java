package com.example.freshmarket.modules.member.dto.response;

import com.example.freshmarket.modules.member.domain.Member;

public record MemberRegisterResponse(
        Long id,
        String email,
        String name,
        String phone,
        Long memberGradeId,
        boolean marketingAgreed,
        String status) {

    public static MemberRegisterResponse from(Member member) {
        return new MemberRegisterResponse(
                member.getId(),
                member.getEmail(),
                member.getName(),
                member.getPhone(),
                member.getMemberGradeId(),
                member.isMarketingAgreed(),
                member.getStatus().name());
    }
}
