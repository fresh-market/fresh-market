package com.example.freshmarket.modules.membergrade.service;

import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import com.example.freshmarket.modules.membergrade.domain.MemberGrade;
import com.example.freshmarket.modules.membergrade.repository.MemberGradeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class MemberGradeServiceImplTest {

    @Mock
    private MemberGradeRepository memberGradeRepository;

    @InjectMocks
    private MemberGradeServiceImpl memberGradeService;

    @Test
    void 기본_등급이_있으면_그대로_반환한다() {
        // given
        MemberGrade grade = MemberGrade.builder()
                .name("테스트등급")
                .discountRate(BigDecimal.ZERO)
                .isDefault(true)
                .build();
        given(memberGradeRepository.findByIsDefaultTrue()).willReturn(Optional.of(grade));

        // when
        MemberGrade result = memberGradeService.getDefaultGrade();

        // then
        assertThat(result).isSameAs(grade);
    }

    @Test
    void 기본_등급이_없으면_DEFAULT_MEMBER_GRADE_NOT_FOUND_예외를_던진다() {
        // given
        given(memberGradeRepository.findByIsDefaultTrue()).willReturn(Optional.empty());

        // when, then
        assertThatThrownBy(() -> memberGradeService.getDefaultGrade())
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.DEFAULT_MEMBER_GRADE_NOT_FOUND);
    }
}
