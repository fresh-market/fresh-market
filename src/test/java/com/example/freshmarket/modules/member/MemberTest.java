package com.example.freshmarket.modules.member;

import com.example.freshmarket.modules.member.domain.Member;
import com.example.freshmarket.modules.member.domain.MemberStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberTest {

    private static final Long DEFAULT_GRADE_ID = 1L;

    private Member.MemberBuilder validBuilder() {
        return Member.builder()
                .email("test@example.com")
                .passwordHash("encodedPassword")
                .name("홍길동")
                .phone("010-1234-5678")
                .memberGradeId(DEFAULT_GRADE_ID)
                .marketingAgreed(true);
    }

    @Test
    void build하면_입력한_값으로_회원이_생성되고_상태는_ACTIVE다() {
        // given
        Member.MemberBuilder builder = validBuilder();

        // when
        Member member = builder.build();

        // then
        assertThat(member.getEmail()).isEqualTo("test@example.com");
        assertThat(member.getPasswordHash()).isEqualTo("encodedPassword");
        assertThat(member.getName()).isEqualTo("홍길동");
        assertThat(member.getPhone()).isEqualTo("010-1234-5678");
        assertThat(member.getMemberGradeId()).isEqualTo(DEFAULT_GRADE_ID);
        assertThat(member.isMarketingAgreed()).isTrue();
        assertThat(member.getStatus()).isEqualTo(MemberStatus.ACTIVE);
        assertThat(member.getDeletedAt()).isNull();
    }

    @Test
    void build하면_마케팅_미동의로도_생성할_수_있다() {
        // given
        Member.MemberBuilder builder = validBuilder().marketingAgreed(false);

        // when
        Member member = builder.build();

        // then
        assertThat(member.isMarketingAgreed()).isFalse();
    }

    @Test
    void email이_없으면_가입할_수_없다() {
        // given
        Member.MemberBuilder builder = validBuilder().email(null);

        // when, then
        assertThatThrownBy(builder::build)
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("email");
    }

    @Test
    void passwordHash가_없으면_가입할_수_없다() {
        // given
        Member.MemberBuilder builder = validBuilder().passwordHash(null);

        // when, then
        assertThatThrownBy(builder::build)
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("passwordHash");
    }

    @Test
    void name이_없으면_가입할_수_없다() {
        // given
        Member.MemberBuilder builder = validBuilder().name(null);

        // when, then
        assertThatThrownBy(builder::build)
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("name");
    }

    @Test
    void phone이_없으면_가입할_수_없다() {
        // given
        Member.MemberBuilder builder = validBuilder().phone(null);

        // when, then
        assertThatThrownBy(builder::build)
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("phone");
    }

    @Test
    void memberGradeId가_없으면_가입할_수_없다() {
        // given
        Member.MemberBuilder builder = validBuilder().memberGradeId(null);

        // when, then
        assertThatThrownBy(builder::build)
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("memberGradeId");
    }
}
