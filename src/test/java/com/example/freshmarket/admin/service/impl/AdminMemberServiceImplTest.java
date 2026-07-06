package com.example.freshmarket.admin.service.impl;

import com.example.freshmarket.admin.entity.Admin;
import com.example.freshmarket.admin.entity.AdminRole;
import com.example.freshmarket.auditlog.AuditLogRepository;
import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import com.example.freshmarket.member.Member;
import com.example.freshmarket.member.MemberStatus;
import com.example.freshmarket.member.repository.MemberRepository;
import com.example.freshmarket.membergrade.MemberGrade;
import com.example.freshmarket.membergrade.repository.MemberGradeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminMemberServiceImplTest {


    @Mock
    private MemberRepository memberRepository;

    @Mock
    private MemberGradeRepository memberGradeRepository;

    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private AdminMemberServiceImpl adminMemberService;

    private Admin createAdmin() {
        return Admin.builder()
                .loginId("admin")
                .passwordHash("password")
                .name("관리자")
                .role(AdminRole.ADMIN)
                .build();
    }

    private Member createBasicMember() {
        Member member =  Member.register("basicmember@example.com",
                "password",
                "일반멤버",
                "일반멤버",
                "01001000110",
                1L,
                true);

        ReflectionTestUtils.setField(member, "id", 1L);
        return member;
    }

    private Member createVipMember() {
        Member member =  Member.register("vipmember@example.com",
                "password",
                "vip멤버",
                "vip멤버123",
                "01001000110",
                2L,
                true);

        ReflectionTestUtils.setField(member, "id", 2L);
        return member;
    }

    private MemberGrade createBasicMemberGrade() {
        MemberGrade grade = MemberGrade.create("basic", BigDecimal.valueOf(0), "일반할인");
        ReflectionTestUtils.setField(grade, "id", 1L);

        return grade;
    }

    private MemberGrade createVipMemberGrade() {
        MemberGrade grade = MemberGrade.create("vip", BigDecimal.valueOf(50), "고급할인");
        ReflectionTestUtils.setField(grade, "id", 2L);

        return grade;
    }

    @Test
    void 멤버차단_성공() {

        // given
        Member member = createBasicMember();
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));

        // when
        adminMemberService.blockMember(member.getId(), 1L);

        // then
        assertThat(member.getStatus()).isEqualTo(MemberStatus.BLOCKED);

    }

    @Test
    void 멤버차단_실패_이미차단된멤버() {

        // given
        Member member = createBasicMember();
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));

        adminMemberService.blockMember(member.getId(), 1L);

        // when then
        assertThatThrownBy(() ->  adminMemberService.blockMember(1L, 1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.ALREADY_BLOCKED_MEMBER);

        assertThat(member.getStatus()).isEqualTo(MemberStatus.BLOCKED);

        // Todo: 테스트코드 마저 작성

    }






}