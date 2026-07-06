package com.example.freshmarket.domain.member;

import com.example.freshmarket.domain.membergrade.MemberGrade;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberTest {

    private static final MemberGrade DEFAULT_GRADE = MemberGrade.builder()
            .name("기본")
            .discountRate(BigDecimal.ZERO)
            .build();

    private Member.MemberBuilder validBuilder() {
        return Member.builder()
                .email("test@example.com")
                .passwordHash("encodedPassword")
                .name("홍길동")
                .phone("010-1234-5678")
                .memberGrade(DEFAULT_GRADE)
                .marketingAgreed(true);
    }

    @Test
    void build하면_입력한_값으로_회원이_생성되고_상태는_ACTIVE다() {
        Member member = validBuilder().build();

        assertThat(member.getEmail()).isEqualTo("test@example.com");
        assertThat(member.getPasswordHash()).isEqualTo("encodedPassword");
        assertThat(member.getName()).isEqualTo("홍길동");
        assertThat(member.getPhone()).isEqualTo("010-1234-5678");
        assertThat(member.getMemberGrade()).isEqualTo(DEFAULT_GRADE);
        assertThat(member.isMarketingAgreed()).isTrue();
        assertThat(member.getStatus()).isEqualTo(MemberStatus.ACTIVE);
        assertThat(member.getDeletedAt()).isNull();
    }

    @Test
    void build하면_마케팅_미동의로도_생성할_수_있다() {
        Member member = validBuilder().marketingAgreed(false).build();

        assertThat(member.isMarketingAgreed()).isFalse();
    }

    @Test
    void email이_없으면_가입할_수_없다() {
        assertThatThrownBy(() -> validBuilder().email(null).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("email");
    }

    @Test
    void passwordHash가_없으면_가입할_수_없다() {
        assertThatThrownBy(() -> validBuilder().passwordHash(null).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("passwordHash");
    }

    @Test
    void name이_없으면_가입할_수_없다() {
        assertThatThrownBy(() -> validBuilder().name(null).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("name");
    }

    @Test
    void phone이_없으면_가입할_수_없다() {
        assertThatThrownBy(() -> validBuilder().phone(null).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("phone");
    }

    @Test
    void memberGrade가_없으면_가입할_수_없다() {
        assertThatThrownBy(() -> validBuilder().memberGrade(null).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("memberGrade");
    }
}
