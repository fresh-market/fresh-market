package com.example.freshmarket.modules.membergrade.repository;

import com.example.freshmarket.modules.membergrade.domain.MemberGrade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberGradeRepository extends JpaRepository<MemberGrade, Long> {

    Optional<MemberGrade> findByIsDefaultTrue();
}
