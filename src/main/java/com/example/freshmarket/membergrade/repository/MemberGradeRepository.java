package com.example.freshmarket.membergrade.repository;

import com.example.freshmarket.membergrade.MemberGrade;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberGradeRepository extends JpaRepository<MemberGrade, Long> {

    // Todo: admin 개발 위해 임시 생성 repository: merge할때 본인 코드로 합치시면 됩니다.

}
