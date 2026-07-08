package com.example.freshmarket.modules.member;

import com.example.freshmarket.modules.cart.repository.CartRepository;
import com.example.freshmarket.modules.member.domain.Member;
import com.example.freshmarket.modules.member.dto.request.MemberRegisterRequest;
import com.example.freshmarket.modules.member.repository.MemberRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class MemberIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private CartRepository cartRepository;

    private MemberRegisterRequest request(String email) {
        return new MemberRegisterRequest(email, "password1234", "홍길동", "010-1234-5678", true);
    }

    // 세션 쿠키 기반이 아닌 JSON REST API라 CSRF 토큰을 발급받을 방법이 없으므로,
    // 테스트에서는 SecurityMockMvcRequestPostProcessors.csrf()로 우회한다.
    private MockHttpServletRequestBuilder registerRequest(MemberRegisterRequest request) throws Exception {
        return post("/api/v1/members")
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request));
    }

    @Test
    void 회원가입에_성공하면_201과_회원_정보를_반환하고_카트도_함께_생성된다() throws Exception {
        // given
        MemberRegisterRequest request = request("test@example.com");

        // when
        MvcResult result = mockMvc.perform(registerRequest(request))
                // then
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").isNumber())
                .andExpect(jsonPath("$.data.email").value("test@example.com"))
                .andExpect(jsonPath("$.data.memberGradeId").isNumber())
                .andExpect(jsonPath("$.data.marketingAgreed").value(true))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andReturn();

        // then (DB에 실제로 반영됐는지 재조회로 검증)
        Long savedId = objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data").path("id").asLong();
        Member saved = memberRepository.findById(savedId).orElseThrow();
        assertThat(cartRepository.count()).isEqualTo(1);
        assertThat(cartRepository.findAll().get(0).getMemberId()).isEqualTo(saved.getId());
    }

    @Test
    void 이메일이_중복되면_409와_DUPLICATE_EMAIL_코드를_반환한다() throws Exception {
        // given: 같은 이메일로 먼저 한 명 가입시켜 중복 상황을 만든다
        mockMvc.perform(registerRequest(request("dup@example.com")));

        // when, then
        mockMvc.perform(registerRequest(request("dup@example.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_EMAIL"));
    }

    @Test
    void 필수값이_비어있으면_400과_INVALID_INPUT_코드를_반환한다() throws Exception {
        // given
        MemberRegisterRequest invalidRequest = new MemberRegisterRequest(
                "not-an-email", "1234", "", "", false);

        // when, then
        mockMvc.perform(registerRequest(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }
}
