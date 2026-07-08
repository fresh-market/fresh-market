package com.example.freshmarket.modules.member.service;

import com.example.freshmarket.modules.member.dto.request.MemberRegisterRequest;
import com.example.freshmarket.modules.member.dto.response.MemberRegisterResponse;

public interface MemberService {

    // F1 회원가입
    MemberRegisterResponse register(MemberRegisterRequest request);

    // Todo: admin 도메인(F27/F30) 필요로 임시 추가. member 담당 팀원과 최종 검토 필요.
    void blockMember(Long memberId);

    void reactivateMember(Long memberId);

    void changeMemberGrade(Long memberId, Long memberGradeId);
}
