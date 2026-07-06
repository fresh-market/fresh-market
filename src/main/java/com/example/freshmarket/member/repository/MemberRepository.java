package com.example.freshmarket.member.repository;

import com.example.freshmarket.member.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {

    // Todo: admin 개발 위해 임시 생성 repository: merge할때 본인 코드로 합치시면 됩니다.

}
