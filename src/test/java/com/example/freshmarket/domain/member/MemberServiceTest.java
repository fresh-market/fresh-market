package com.example.freshmarket.domain.member;

import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import com.example.freshmarket.domain.cart.Cart;
import com.example.freshmarket.domain.cart.CartRepository;
import com.example.freshmarket.domain.membergrade.MemberGrade;
import com.example.freshmarket.domain.membergrade.MemberGradeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private MemberGradeRepository memberGradeRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private MemberService memberService;

    private static final MemberGrade DEFAULT_GRADE = MemberGrade.builder()
            .name("기본")
            .discountRate(BigDecimal.ZERO)
            .build();

    private MemberRegisterRequest validRequest() {
        return new MemberRegisterRequest(
                "test@example.com", "password1234", "홍길동", "010-1234-5678", true);
    }

    @Test
    void 중복된_이메일이_없으면_회원가입에_성공하고_카트도_함께_생성된다() {
        MemberRegisterRequest request = validRequest();
        given(memberRepository.existsByEmail(request.email())).willReturn(false);
        given(memberGradeRepository.findByName(MemberGrade.DEFAULT_GRADE_NAME)).willReturn(Optional.of(DEFAULT_GRADE));
        given(passwordEncoder.encode(request.password())).willReturn("encodedPassword");

        MemberRegisterResponse response = memberService.register(request);

        assertThat(response.email()).isEqualTo(request.email());
        assertThat(response.name()).isEqualTo(request.name());
        assertThat(response.phone()).isEqualTo(request.phone());
        assertThat(response.gradeName()).isEqualTo(DEFAULT_GRADE.getName());
        assertThat(response.marketingAgreed()).isTrue();
        assertThat(response.status()).isEqualTo(MemberStatus.ACTIVE.name());

        ArgumentCaptor<Member> memberCaptor = ArgumentCaptor.forClass(Member.class);
        verify(memberRepository).save(memberCaptor.capture());
        assertThat(memberCaptor.getValue().getPasswordHash()).isEqualTo("encodedPassword");

        ArgumentCaptor<Cart> cartCaptor = ArgumentCaptor.forClass(Cart.class);
        verify(cartRepository).save(cartCaptor.capture());
        assertThat(cartCaptor.getValue().getMember()).isSameAs(memberCaptor.getValue());
    }

    @Test
    void 이메일이_중복되면_DUPLICATE_EMAIL_예외가_발생하고_저장하지_않는다() {
        MemberRegisterRequest request = validRequest();
        given(memberRepository.existsByEmail(request.email())).willReturn(true);

        assertThatThrownBy(() -> memberService.register(request))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.DUPLICATE_EMAIL);

        verify(memberRepository, never()).save(any());
        verify(cartRepository, never()).save(any());
    }

    @Test
    void 기본_등급이_없으면_DEFAULT_MEMBER_GRADE_NOT_FOUND_예외가_발생하고_저장하지_않는다() {
        MemberRegisterRequest request = validRequest();
        given(memberRepository.existsByEmail(request.email())).willReturn(false);
        given(memberGradeRepository.findByName(MemberGrade.DEFAULT_GRADE_NAME)).willReturn(Optional.empty());

        assertThatThrownBy(() -> memberService.register(request))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.DEFAULT_MEMBER_GRADE_NOT_FOUND);

        verify(memberRepository, never()).save(any());
        verify(cartRepository, never()).save(any());
    }
}
