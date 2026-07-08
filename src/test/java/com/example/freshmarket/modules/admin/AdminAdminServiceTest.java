package com.example.freshmarket.modules.admin;

import com.example.freshmarket.modules.admin.dto.AdminLoginResponse;
import com.example.freshmarket.modules.admin.dto.AdminRegisterRequest;
import com.example.freshmarket.modules.admin.dto.AdminRegisterResponse;
import com.example.freshmarket.modules.admin.entity.Admin;
import com.example.freshmarket.modules.admin.entity.AdminRole;
import com.example.freshmarket.modules.admin.repository.AdminRepository;
import com.example.freshmarket.modules.admin.service.AdminAdminService;
import com.example.freshmarket.modules.admin.userdetails.AdminUserDetails;
import com.example.freshmarket.modules.auditlog.AuditLogRepository;
import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminAdminServiceTest {

    @Mock
    private AdminRepository adminRepository;

    @Mock
    private AuditLogRepository auditLogRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private SecurityContextRepository securityContextRepository;

    @InjectMocks
    private AdminAdminService adminAdminService;

    // ===== 테스트용 Admin 생성 헬퍼 =====

    private Admin createAdmin(String loginId, String passwordHash, String name, AdminRole role) {
        return Admin.builder()
                .loginId(loginId)
                .passwordHash(passwordHash)
                .name(name)
                .role(role)
                .build();
    }

    private Admin createSuperAdmin() {
        return createAdmin("superadmin", "encodedPassword", "최고관리자", AdminRole.SUPER_ADMIN);
    }

    private Admin createNormalAdmin() {
        return createAdmin("normaladmin", "encodedPassword", "일반관리자", AdminRole.ADMIN);
    }

    @Test
    void 로그인_성공() {

        // given
        Admin admin = createAdmin("admin", "password", "관리자", AdminRole.ADMIN);
        AdminUserDetails userDetails = new AdminUserDetails(admin);
        Authentication authenticated =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authenticated);

        HttpServletRequest httpRequest = mock(HttpServletRequest.class);
        HttpServletResponse httpResponse = mock(HttpServletResponse.class);

        // when
        AdminLoginResponse response = adminAdminService.login("admin", "password", httpRequest, httpResponse);

        // then
        assertThat(response.name()).isEqualTo("관리자");
        assertThat(response.role()).isEqualTo(AdminRole.ADMIN);
        verify(securityContextRepository).saveContext(any(), eq(httpRequest), eq(httpResponse)); // 세션 저장 호출 검증
    }

    @Test
    void 로그인_실패_잘못된정보입력() {

        // given: AuthenticationManager가 인증 실패(아이디 없음이든 비번 틀림이든 동일하게 처리)
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("bad credentials"));

        // when then
        assertThatThrownBy(() -> adminAdminService.login(
                "admin", "wrongPassword", mock(HttpServletRequest.class), mock(HttpServletResponse.class)))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_PASSWORD);
    }

    @Test
    void 관리자등록_성공() {

        // given
        AdminRegisterRequest request = new AdminRegisterRequest(
                "admin",
                "password",
                "관리자");

        // 요청을 보내는 주체(SUPER_ADMIN) - 등록되는 대상 admin과는 별개
        Admin superAdmin = createSuperAdmin();

        // save()로 실제 저장됐다고 가정할 결과 admin
        Admin savedAdmin = createAdmin(request.loginId(), "encodedPassword", request.name(), AdminRole.ADMIN);
        // id는 Builder로 못 받음(DB가 채워주는 값) -> register()가 savedAdmin.getId()를 쓰므로
        // 실제 저장된 것처럼 테스트에서만 강제로 채워줌
        ReflectionTestUtils.setField(savedAdmin, "id", 1L);

        // when
        when(adminRepository.findById(1L)).thenReturn(Optional.of(superAdmin));
        when(adminRepository.existsByLoginId("admin")).thenReturn(false);
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        // request.toEntity(...)는 호출할 때마다 새 인스턴스를 만들기 때문에(equals 미구현),
        // 구체적인 인스턴스로 매칭하면 실제 register() 내부 호출과 절대 일치하지 않는다 -> any() 사용
        when(adminRepository.save(any(Admin.class))).thenReturn(savedAdmin);

        AdminRegisterResponse response = adminAdminService.register(request, 1L);

        // then
        assertThat(response.name()).isEqualTo("관리자");
        assertThat(response.role()).isEqualTo(AdminRole.ADMIN);
    }

    @Test
    void 관리자등록_실패_요청자없음() {

        // given
        AdminRegisterRequest request = new AdminRegisterRequest("admin", "password", "관리자");
        when(adminRepository.findById(1L)).thenReturn(Optional.empty());

        // when then
        assertThatThrownBy(() -> adminAdminService.register(request, 1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.ADMIN_NOT_FOUND);
    }

    @Test
    void 관리자등록_실패_요청자가_SUPER_ADMIN_아님() {

        // given
        AdminRegisterRequest request = new AdminRegisterRequest("admin", "password", "관리자");
        Admin normalAdmin = createNormalAdmin();

        when(adminRepository.findById(1L)).thenReturn(Optional.of(normalAdmin));

        // when then
        assertThatThrownBy(() -> adminAdminService.register(request, 1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_SUPER_ADMIN);
    }

    @Test
    void 관리자등록_실패_로그인아이디중복() {

        // given
        AdminRegisterRequest request = new AdminRegisterRequest("admin", "password", "관리자");
        Admin superAdmin = createSuperAdmin();

        when(adminRepository.findById(1L)).thenReturn(Optional.of(superAdmin));
        when(adminRepository.existsByLoginId("admin")).thenReturn(true);

        // when then
        assertThatThrownBy(() -> adminAdminService.register(request, 1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.DUPLICATE_LOGIN_ID);

        // 중복이면 save까지 가면 안 됨
        verify(adminRepository, never()).save(any(Admin.class));
    }

    @Test
    void 관리자삭제_성공() {

        // given
        Admin superAdmin = createSuperAdmin();

        when(adminRepository.findById(1L)).thenReturn(Optional.of(superAdmin));
        when(adminRepository.existsById(2L)).thenReturn(true);

        // when
        adminAdminService.deleteAdmin(2L, 1L);

        // then
        verify(auditLogRepository).save(any());
        verify(adminRepository).deleteById(2L);
    }

    @Test
    void 관리자삭제_실패_요청자없음() {

        // given
        when(adminRepository.findById(1L)).thenReturn(Optional.empty());

        // when then
        assertThatThrownBy(() -> adminAdminService.deleteAdmin(2L, 1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.ADMIN_NOT_FOUND);

        verify(adminRepository, never()).deleteById(any());
    }

    @Test
    void 관리자삭제_실패_요청자가_SUPER_ADMIN_아님() {

        // given
        Admin normalAdmin = createNormalAdmin();

        when(adminRepository.findById(1L)).thenReturn(Optional.of(normalAdmin));

        // when then
        assertThatThrownBy(() -> adminAdminService.deleteAdmin(2L, 1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_SUPER_ADMIN);

        verify(adminRepository, never()).deleteById(any());
    }

    @Test
    void 관리자삭제_실패_대상관리자없음() {

        // given
        Admin superAdmin = createSuperAdmin();

        when(adminRepository.findById(1L)).thenReturn(Optional.of(superAdmin));
        when(adminRepository.existsById(2L)).thenReturn(false);

        // when then
        assertThatThrownBy(() -> adminAdminService.deleteAdmin(2L, 1L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.ADMIN_NOT_FOUND);

        verify(adminRepository, never()).deleteById(any());
    }
}
