package com.example.freshmarket.modules.admin;

import com.example.freshmarket.modules.admin.service.AdminMemberService;
import com.example.freshmarket.modules.auditlog.AuditLogRepository;
import com.example.freshmarket.modules.member.service.MemberService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

// AdminMemberService는 이제 Member 도메인을 직접 건드리지 않고 MemberService에 위임한다.
// 차단/활성화/탈퇴 등 상태 전이 규칙 자체(이미 차단됨, 탈퇴한 회원 등)는
// MemberService/Member 엔티티 쪽 테스트에서 검증하고, 여기서는 admin이 올바른
// MemberService 메서드를 호출하는지 + 등급변경 시 audit_log를 남기는지만 검증한다.
@ExtendWith(MockitoExtension.class)
class AdminMemberServiceTest {

    @Mock
    private MemberService memberService;

    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private AdminMemberService adminMemberService;

    @Test
    void 멤버차단_MemberService에_위임() {

        // when
        adminMemberService.blockMember(1L, 100L);

        // then
        verify(memberService).blockMember(1L);
    }

    @Test
    void 멤버차단해제_MemberService에_위임() {

        // when
        adminMemberService.unBlockMember(1L, 100L);

        // then
        verify(memberService).reactivateMember(1L);
    }

    @Test
    void 멤버등급변경_MemberService호출_및_감사로그기록() {

        // when
        adminMemberService.changeMemberGrade(1L, 2L, 100L);

        // then
        verify(memberService).changeMemberGrade(1L, 2L);
        verify(auditLogRepository).save(any());
    }
}
