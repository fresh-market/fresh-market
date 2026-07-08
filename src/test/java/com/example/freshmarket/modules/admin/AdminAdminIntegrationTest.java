package com.example.freshmarket.modules.admin;

import com.example.freshmarket.modules.admin.dto.AdminLoginRequest;
import com.example.freshmarket.modules.admin.dto.AdminRegisterRequest;
import com.example.freshmarket.modules.admin.entity.Admin;
import com.example.freshmarket.modules.admin.entity.AdminRole;
import com.example.freshmarket.modules.admin.repository.AdminRepository;
import com.example.freshmarket.modules.auditlog.AuditLogRepository;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
@Transactional
class AdminAdminIntegrationTest {

    private static final String RAW_PASSWORD = "password1234!";

    @Autowired private MockMvc mockMvc;
    @Autowired private JsonMapper objectMapper;
    @Autowired private AdminRepository adminRepository;
    @Autowired private AuditLogRepository auditLogRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private Admin superAdmin;
    private Admin normalAdmin;

    @BeforeEach
    void setUp() {
        // 로그인 검증(PasswordEncoder.matches)까지 실제로 태우기 위해 평문이 아니라 인코딩된 비밀번호로 저장
        superAdmin = adminRepository.save(Admin.builder()
                .loginId("superadmin")
                .passwordHash(passwordEncoder.encode(RAW_PASSWORD))
                .name("최고관리자")
                .role(AdminRole.SUPER_ADMIN)
                .build());

        normalAdmin = adminRepository.save(Admin.builder()
                .loginId("normaladmin")
                .passwordHash(passwordEncoder.encode(RAW_PASSWORD))
                .name("일반관리자")
                .role(AdminRole.ADMIN)
                .build());
    }

    // 로그인 후 세션을 받아, 이후 요청에 .session(session)으로 재사용 (진짜 세션 기반 인증 흐름 그대로 검증)
    private MockHttpSession loginAndGetSession(String loginId, String password) throws Exception {
        String body = objectMapper.writeValueAsString(new AdminLoginRequest(loginId, password));

        MvcResult result = mockMvc.perform(post("/api/admin/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();

        return (MockHttpSession) result.getRequest().getSession(false);
    }

    // ===================== 로그인 (F26) =====================

    @Test
    void 관리자_로그인_성공() throws Exception {
        // given
        String body = objectMapper.writeValueAsString(new AdminLoginRequest(superAdmin.getLoginId(), RAW_PASSWORD));

        // when, then
        mockMvc.perform(post("/api/admin/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("최고관리자"))
                .andExpect(jsonPath("$.data.role").value("SUPER_ADMIN"));
    }

    @Test
    void 관리자_로그인_실패_비밀번호_불일치() throws Exception {
        String body = objectMapper.writeValueAsString(new AdminLoginRequest(superAdmin.getLoginId(), "wrongPassword"));

        mockMvc.perform(post("/api/admin/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PASSWORD"));
    }

    @Test
    void 관리자_로그인_실패_존재하지_않는_아이디() throws Exception {
        // 존재하지 않는 아이디도 비밀번호 오류와 동일하게 처리 (계정 존재 여부 노출 방지, AdminAdminServiceImpl 주석 참고)
        String body = objectMapper.writeValueAsString(new AdminLoginRequest("no_such_admin", RAW_PASSWORD));

        mockMvc.perform(post("/api/admin/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PASSWORD"));
    }

    @Test
    void 로그인하지_않고_관리자를_등록하면_실패한다() throws Exception {
        String body = objectMapper.writeValueAsString(new AdminRegisterRequest("newAdmin", RAW_PASSWORD, "새관리자"));

        // SecurityConfig에 별도 AuthenticationEntryPoint/formLogin이 없어서
        // 미인증 접근 시 Spring Security 기본값인 403이 내려옴 (401 아님)
        mockMvc.perform(post("/api/admin")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    // ===================== 관리자 등록 (F27) =====================

    @Test
    void SUPER_ADMIN은_관리자를_등록할_수_있다() throws Exception {
        MockHttpSession session = loginAndGetSession(superAdmin.getLoginId(), RAW_PASSWORD);
        String newLoginId = "newadmin";
        String body = objectMapper.writeValueAsString(new AdminRegisterRequest(newLoginId, RAW_PASSWORD, "새관리자"));

        mockMvc.perform(post("/api/admin")
                        .with(csrf())
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("새관리자"))
                .andExpect(jsonPath("$.data.role").value("ADMIN"));

        assertThat(adminRepository.existsByLoginId(newLoginId)).isTrue();
        assertThat(auditLogRepository.findAll())
                .anyMatch(log -> log.getAction().equals("관리자 등록") && log.getAdminId().equals(superAdmin.getId()));
    }

    @Test
    void 일반_관리자는_관리자를_등록할_수_없다() throws Exception {
        MockHttpSession session = loginAndGetSession(normalAdmin.getLoginId(), RAW_PASSWORD);
        String newLoginId = "newadmin";
        String body = objectMapper.writeValueAsString(new AdminRegisterRequest(newLoginId, RAW_PASSWORD, "새관리자"));

        mockMvc.perform(post("/api/admin")
                        .with(csrf())
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("NOT_SUPER_ADMIN"));

        assertThat(adminRepository.existsByLoginId(newLoginId)).isFalse();
    }

    @Test
    void 이미_존재하는_로그인_아이디로_등록하면_실패한다() throws Exception {
        MockHttpSession session = loginAndGetSession(superAdmin.getLoginId(), RAW_PASSWORD);
        String body = objectMapper.writeValueAsString(
                new AdminRegisterRequest(normalAdmin.getLoginId(), RAW_PASSWORD, "중복아이디"));

        mockMvc.perform(post("/api/admin")
                        .with(csrf())
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("DUPLICATE_LOGIN_ID"));
    }

    // ===================== 관리자 삭제 (F27) =====================

    @Test
    void SUPER_ADMIN은_관리자를_삭제할_수_있다() throws Exception {
        MockHttpSession session = loginAndGetSession(superAdmin.getLoginId(), RAW_PASSWORD);

        mockMvc.perform(delete("/api/admin/{adminId}", normalAdmin.getId())
                        .with(csrf())
                        .session(session))
                .andExpect(status().isOk());

        assertThat(adminRepository.existsById(normalAdmin.getId())).isFalse();
        assertThat(auditLogRepository.findAll())
                .anyMatch(log -> log.getAction().equals("관리자 삭제") && log.getAdminId().equals(superAdmin.getId()));
    }

    @Test
    void 일반_관리자는_관리자를_삭제할_수_없다() throws Exception {
        MockHttpSession session = loginAndGetSession(normalAdmin.getLoginId(), RAW_PASSWORD);

        mockMvc.perform(delete("/api/admin/{adminId}", superAdmin.getId())
                        .with(csrf())
                        .session(session))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("NOT_SUPER_ADMIN"));

        assertThat(adminRepository.existsById(superAdmin.getId())).isTrue();
    }

    @Test
    void 존재하지_않는_관리자를_삭제하면_실패한다() throws Exception {
        MockHttpSession session = loginAndGetSession(superAdmin.getLoginId(), RAW_PASSWORD);

        mockMvc.perform(delete("/api/admin/{adminId}", 999_999L)
                        .with(csrf())
                        .session(session))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ADMIN_NOT_FOUND"));
    }
}