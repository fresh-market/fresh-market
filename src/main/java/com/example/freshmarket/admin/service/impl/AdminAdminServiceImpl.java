package com.example.freshmarket.admin.service.impl;

import com.example.freshmarket.admin.dto.AdminLoginResponse;
import com.example.freshmarket.admin.dto.AdminRegisterRequest;
import com.example.freshmarket.admin.dto.AdminRegisterResponse;
import com.example.freshmarket.admin.entity.Admin;
import com.example.freshmarket.admin.entity.AdminRole;
import com.example.freshmarket.admin.repository.AdminRepository;
import com.example.freshmarket.admin.service.AdminAdminService;
import com.example.freshmarket.admin.userdetails.AdminUserDetails;
import com.example.freshmarket.auditlog.AuditLog;
import com.example.freshmarket.auditlog.AuditLogRepository;
import com.example.freshmarket.common.exception.BusinessException;
import com.example.freshmarket.common.exception.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminAdminServiceImpl implements AdminAdminService {

    private final AdminRepository adminRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    // 현재 시큐리티 미적용
    @Override
    public AdminLoginResponse login(String loginId, String password,
                                    HttpServletRequest httpRequest, HttpServletResponse httpResponse) {

        /** [김현우] ☆login 동작원리☆
         * AuthenticationManager의 구현체는 ProviderManager로,
         * 다양한 AuthenticationProvider를 들고 있는데 현재 로직과 같이
         * UserDetailsService와 PasswordEncoder가 둘 다 빈으로 등록되어 있으면
         * 그 중 DaoAuthenticationProvider를 사용한다.
         * 이 Provider가 AdminUserDetailsService.loadUserByUsername(),
         * PasswordEncoder.matches()를 호출한다.
         *
         * PasswordEncoder.matches() == false일 때 Provider는
         * BadCredentialsException이라는 예외를 던진다.
         * 존재하지 않는 username을 입력했을 경우에는 loadUserByUsername()에서
         * UsernameNotFoundException을 던지는데, 개인정보 보호 차원에서
         * username과 password 중 무엇이 잘못되었는지 모르도록 Provider가
         * 이 예외를 잡아 BadCredentialsException로 변환하여 처리한다.
         * 즉 두 경우 모두 응답에서는 BadCredentialsException로 보인다.
         *
         * 우리 프로젝트에서는 ErrorResponse로 템플릿을 통일했기 때문에
         * try-catch에서 BusinessException으로 처리하여 응답한다.
         *
         * 같은 맥락의 원칙이 우리 프로젝트 api-design-rationale.md에도 있다:
         *  "권한 없으면 존재 여부와 무관하게 동일한 응답을 준다" — 리소스 조회에 대한
         *  내용이지만, 로그인에서 계정 존재 여부를 숨기는 것도 같은 원리다.
         *
         * rest방식이 아닌 view에서는 컨트롤러가 아니라 securityConfig 안의
         * filterChain에서 .formLogin()을 사용해 로그인을 처리하는데,
         * 이 경우 authenticationManager.authenticate()를 직접 호출하는
         * 코드를 작성하지 않아도 내부에서 위의 과정을 처리해준다.
         */

        Authentication authentication;

        try {
            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(loginId, password));
         } catch (AuthenticationException e) {
            // DaoAuthenticationProvider는 기본적으로 아이디 없음/비번 틀림을 둘 다
            // BadCredentialsException으로 감춰줌 (계정 존재 여부 노출 방지)
            throw new BusinessException(ErrorCode.INVALID_PASSWORD);
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, httpRequest, httpResponse);

        AdminUserDetails details = (AdminUserDetails) authentication.getPrincipal();
        return AdminLoginResponse.from(details.getAdmin());
    }

    @Override
    @Transactional
    public AdminRegisterResponse register(AdminRegisterRequest request, Long id) {

        Admin admin = adminRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));

        if (admin.getRole() != AdminRole.SUPER_ADMIN) {
            throw new BusinessException(ErrorCode.NOT_SUPER_ADMIN);
        }

        if (adminRepository.existsByLoginId(request.loginId())) {
            throw new BusinessException(ErrorCode.DUPLICATE_LOGIN_ID);
        }

        String encodedPassword = passwordEncoder.encode(request.password());
        Admin savedAdmin = adminRepository.save(request.toEntity(encodedPassword));

        auditLogRepository.save(AuditLog.create(
                id,
                "관리자 등록",
                savedAdmin.getId().toString() + "번 관리자",
                null));

        return AdminRegisterResponse.from(savedAdmin);
    }

//    @Override
//    @Transactional
//    public void changeRole(Long targetAdminId, AdminRole newRole, Long requesterId) {
//        Admin admin = adminRepository.findById(requesterId)
//                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
//
//        if (admin.getRole() != AdminRole.SUPER_ADMIN) {
//            throw new BusinessException(ErrorCode.NOT_SUPER_ADMIN);
//        }
//
//        Admin targetAdmin = adminRepository.findById(targetAdminId)
//                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));
//
//        targetAdmin.updateRole(newRole);
//    }

    @Override
    @Transactional
    public void deleteAdmin(Long targetAdminId, Long requesterId) {

        Admin admin = adminRepository.findById(requesterId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ADMIN_NOT_FOUND));

        if (admin.getRole() != AdminRole.SUPER_ADMIN) {
            throw new BusinessException(ErrorCode.NOT_SUPER_ADMIN);
        }

        if (!adminRepository.existsById(targetAdminId)) {
            throw new BusinessException(ErrorCode.ADMIN_NOT_FOUND);
        }

        auditLogRepository.save(AuditLog.create(
                requesterId,
                "관리자 삭제",
                targetAdminId + "번 관리자",
                null));

        adminRepository.deleteById(targetAdminId);
    }
}
