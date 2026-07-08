package com.example.freshmarket.modules.member.repository;

import com.example.freshmarket.modules.member.domain.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {

    // Todo: 회원 담당 팀원 엔티티가 나오면 본인 코드로 합치시면 됩니다.

}
