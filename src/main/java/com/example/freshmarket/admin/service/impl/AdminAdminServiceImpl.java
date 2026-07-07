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

        Authentication authentication;

        try {
            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(loginId, password));
         } catch (AuthenticationException e) {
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
