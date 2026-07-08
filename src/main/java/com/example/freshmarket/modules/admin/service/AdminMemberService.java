package com.example.freshmarket.modules.admin.service;

import com.example.freshmarket.modules.auditlog.AuditLog;
import com.example.freshmarket.modules.auditlog.AuditLogRepository;
import com.example.freshmarket.modules.member.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminMemberService {

    private final MemberService memberService;
    private final AuditLogRepository auditLogRepository;

    @Transactional
    public void blockMember(Long memberId, Long adminId) {
        // 회원의 탈퇴/차단 여부 검증은 MemberService.blockMember() -> Member.block()에서 처리
        memberService.blockMember(memberId);

        // 시퀀스 다이어그램 상 block은 auditlog 기록 안함
    }

    @Transactional
    public void unBlockMember(Long memberId, Long adminId) {
        memberService.reactivateMember(memberId);
    }

    @Transactional
    public void changeMemberGrade(Long memberId, Long gradeId, Long adminId) {
        memberService.changeMemberGrade(memberId, gradeId);

        auditLogRepository.save(AuditLog.create(adminId, "멤버 등급 변경", memberId + "번 회원", null));
    }
}
