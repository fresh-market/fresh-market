package com.example.freshmarket.modules.membergrade.service;

import com.example.freshmarket.modules.membergrade.domain.MemberGrade;

public interface MemberGradeService {

    // F1 회원가입: 신규 회원에게 부여할 기본 등급 조회
    MemberGrade getDefaultGrade();
}
