package com.example.freshmarket.modules.member;

import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import com.example.freshmarket.modules.cart.service.CartService;
import com.example.freshmarket.modules.member.domain.Member;
import com.example.freshmarket.modules.member.domain.MemberStatus;
import com.example.freshmarket.modules.member.dto.request.MemberRegisterRequest;
import com.example.freshmarket.modules.member.dto.response.MemberRegisterResponse;
import com.example.freshmarket.modules.member.repository.MemberRepository;
import com.example.freshmarket.modules.member.service.MemberServiceImpl;
import com.example.freshmarket.modules.membergrade.domain.MemberGrade;
import com.example.freshmarket.modules.membergrade.service.MemberGradeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MemberServiceImplTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private MemberGradeService memberGradeService;

    @Mock
    private CartService cartService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private MemberServiceImpl memberService;

    private MemberRegisterRequest validRequest() {
        return new MemberRegisterRequest(
                "test@example.com", "password1234", "홍길동", "010-1234-5678", true);
    }

    @Test
    void 중복된_이메일이_없으면_회원가입에_성공하고_카트도_함께_생성된다() {
        // given: MemberServiceImpl은 defaultGrade.getId()만 읽으므로, 그 외 필드는 이 테스트와 무관하다.
        MemberGrade defaultGrade = mock(MemberGrade.class);
        given(defaultGrade.getId()).willReturn(1L);
        MemberRegisterRequest request = validRequest();
        given(memberRepository.existsByEmail(request.email())).willReturn(false);
        given(memberGradeService.getDefaultGrade()).willReturn(defaultGrade);
        given(passwordEncoder.encode(request.password())).willReturn("encodedPassword");

        // when
        MemberRegisterResponse response = memberService.register(request);

        // then
        assertThat(response.email()).isEqualTo(request.email());
        assertThat(response.name()).isEqualTo(request.name());
        assertThat(response.phone()).isEqualTo(request.phone());
        assertThat(response.memberGradeId()).isEqualTo(defaultGrade.getId());
        assertThat(response.marketingAgreed()).isTrue();
        assertThat(response.status()).isEqualTo(MemberStatus.ACTIVE.name());

        ArgumentCaptor<Member> memberCaptor = ArgumentCaptor.forClass(Member.class);
        verify(memberRepository).save(memberCaptor.capture());
        assertThat(memberCaptor.getValue().getPasswordHash()).isEqualTo("encodedPassword");

        verify(cartService).createForMember(memberCaptor.getValue());
    }

    @Test
    void 이메일이_중복되면_DUPLICATE_EMAIL_예외가_발생하고_저장하지_않는다() {
        // given
        MemberRegisterRequest request = validRequest();
        given(memberRepository.existsByEmail(request.email())).willReturn(true);

        // when, then
        assertThatThrownBy(() -> memberService.register(request))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.DUPLICATE_EMAIL);

        // then (부수효과 없음 검증)
        verify(memberRepository, never()).save(any());
        verify(cartService, never()).createForMember(any());
    }

    @Test
    void 기본_등급_조회에_실패하면_예외를_전파하고_저장하지_않는다() {
        // given: "기본 등급이 없을 때 무슨 예외를 던질지"는 MemberGradeServiceImpl의 책임이라
        // 여기서는 그 예외가 그대로 전파되는지, 그로 인해 아무것도 저장되지 않는지만 검증한다.
        MemberRegisterRequest request = validRequest();
        given(memberRepository.existsByEmail(request.email())).willReturn(false);
        given(memberGradeService.getDefaultGrade())
                .willThrow(new BusinessException(ErrorCode.DEFAULT_MEMBER_GRADE_NOT_FOUND));

        // when, then
        assertThatThrownBy(() -> memberService.register(request))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.DEFAULT_MEMBER_GRADE_NOT_FOUND);

        // then (부수효과 없음 검증)
        verify(memberRepository, never()).save(any());
        verify(cartService, never()).createForMember(any());
    }
}
