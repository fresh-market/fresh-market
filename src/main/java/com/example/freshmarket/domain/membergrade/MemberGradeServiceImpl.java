package com.example.freshmarket.domain.membergrade;

import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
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
}
