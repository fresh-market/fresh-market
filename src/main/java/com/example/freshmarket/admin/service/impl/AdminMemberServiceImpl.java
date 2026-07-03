package com.example.freshmarket.admin.service.impl;

import com.example.freshmarket.admin.service.AdminMemberService;
import com.example.freshmarket.auditlog.AuditLog;
import com.example.freshmarket.auditlog.AuditLogRepository;
import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import com.example.freshmarket.member.Member;
import com.example.freshmarket.member.repository.MemberRepository;
import com.example.freshmarket.membergrade.repository.MemberGradeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminMemberServiceImpl implements AdminMemberService {

    private final MemberRepository memberRepository;
    private final MemberGradeRepository memberGradeRepository;
    private final AuditLogRepository auditLogRepository;

    @Override
    @Transactional
    public void blockMember(Long memberId, Long adminId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

        // 회원의 탈퇴, 차단 여부 검증은 Member.block()에서 하고있음

        member.block();

        // 시퀀스 다이어그램 상 block은 auditlog 기록 안함
    }

    @Override
    @Transactional
    public void unBlockMember(Long memberId, Long adminId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

        member.reactivate();
    }

    @Override
    @Transactional
    public void changeMemberGrade(Long memberId, Long gradeId, Long adminId) {

        if (!memberGradeRepository.existsById(gradeId)) {
            throw new BusinessException(ErrorCode.GRADE_NOT_FOUND);
        }

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

        member.changeGrade(gradeId);

        auditLogRepository.save(AuditLog.create(adminId, "멤버 등급 변경", memberId + "번 회원", null));
    }
}
