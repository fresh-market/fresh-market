package com.example.freshmarket.domain.member;

public record MemberRegisterResponse(
        Long id,
        String email,
        String name,
        String phone,
        String gradeName,
        boolean marketingAgreed,
        String status) {

    public static MemberRegisterResponse from(Member member) {
        return new MemberRegisterResponse(
                member.getId(),
                member.getEmail(),
                member.getName(),
                member.getPhone(),
                member.getMemberGrade().getName(),
                member.isMarketingAgreed(),
                member.getStatus().name());
    }
}
