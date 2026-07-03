package com.example.freshmarket.admin.service;

public interface AdminMemberService {

    void blockMember(Long memberId, Long adminId);

    void unBlockMember(Long memberId, Long adminId);

    void changeMemberGrade(Long memberId, Long gradeId, Long adminId);
}
