package com.example.freshmarket.modules.membergrade.service;

import com.example.freshmarket.modules.membergrade.domain.MemberGrade;

public interface MemberGradeService {

    // F1 회원가입: 신규 회원에게 부여할 기본 등급 조회
    MemberGrade getDefaultGrade();

    // Todo: admin 도메인(F30 등급변경) 필요로 임시 추가. membergrade 담당 팀원과 최종 검토 필요.
    boolean existsById(Long gradeId);
}
