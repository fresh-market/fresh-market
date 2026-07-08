package com.example.freshmarket.modules.membergrade.service;

import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import com.example.freshmarket.modules.membergrade.domain.MemberGrade;
import com.example.freshmarket.modules.membergrade.repository.MemberGradeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MemberGradeServiceImpl implements MemberGradeService {

    private final MemberGradeRepository memberGradeRepository;

    @Override
    public MemberGrade getDefaultGrade() {
        return memberGradeRepository.findByIsDefaultTrue()
                .orElseThrow(() -> new BusinessException(ErrorCode.DEFAULT_MEMBER_GRADE_NOT_FOUND));
    }

    @Override
    public boolean existsById(Long gradeId) {
        return memberGradeRepository.existsById(gradeId);
    }
}
