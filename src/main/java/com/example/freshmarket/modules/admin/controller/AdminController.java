package com.example.freshmarket.modules.admin.controller;

import com.example.freshmarket.modules.admin.dto.AdminLoginRequest;
import com.example.freshmarket.modules.admin.dto.AdminLoginResponse;
import com.example.freshmarket.modules.admin.dto.AdminRegisterRequest;
import com.example.freshmarket.modules.admin.dto.AdminRegisterResponse;
import com.example.freshmarket.modules.admin.dto.MemberGradeChangeRequest;
import com.example.freshmarket.modules.admin.service.AdminAdminService;
import com.example.freshmarket.modules.admin.service.AdminMemberService;
import com.example.freshmarket.modules.admin.userdetails.AdminUserDetails;
import com.example.freshmarket.common.response.SuccessResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminAdminService adminService;
    private final AdminMemberService adminMemberService;

    // ============== Admin ==============

    @PostMapping("/login")
    public SuccessResponse<AdminLoginResponse> login(@RequestBody @Valid AdminLoginRequest request,
                                                     HttpServletRequest httpRequest,
                                                     HttpServletResponse httpResponse) {
        AdminLoginResponse response = adminService.login(request.loginId(), request.password(), httpRequest, httpResponse);
        return SuccessResponse.of(response);
    }

    @PostMapping
    public SuccessResponse<AdminRegisterResponse> register(
            @RequestBody @Valid AdminRegisterRequest request,
            @AuthenticationPrincipal AdminUserDetails details) {

        AdminRegisterResponse response = adminService.register(request, details.getAdmin().getId());
        return SuccessResponse.of(response);
    }

    // 관리자 -> 관리자 역할 수정 애매해서 주석처리함
//    @PatchMapping("/{adminId}/role")
//    public SuccessResponse<Void> updateRole(@PathVariable Long adminId) {
//
//
//        return SuccessResponse.of(null);
//    }

    @DeleteMapping("/{adminId}")
    public SuccessResponse<Void> deleteAdmin(@PathVariable Long adminId,
                            @AuthenticationPrincipal AdminUserDetails details) {

        adminService.deleteAdmin(adminId, details.getAdmin().getId());

        return SuccessResponse.of(null);
    }

    // ============== Member ==============

    @PatchMapping("/members/{memberId}/block")
    public SuccessResponse<Void> blockMember(@PathVariable Long memberId,
                                             @AuthenticationPrincipal AdminUserDetails details) {

        adminMemberService.blockMember(memberId, details.getAdmin().getId());
        return SuccessResponse.of(null);
    }

    @PatchMapping("/members/{memberId}/unblock")
    public SuccessResponse<Void> unBlockMember(@PathVariable Long memberId,
                                               @AuthenticationPrincipal AdminUserDetails details) {

        adminMemberService.unBlockMember(memberId, details.getAdmin().getId());
        return SuccessResponse.of(null);
    }

    @PatchMapping("/members/{memberId}/grade")
    public SuccessResponse<Void> changeMemberGrade(@PathVariable Long memberId,
                                                   @AuthenticationPrincipal AdminUserDetails details,
                                                    @RequestBody @Valid MemberGradeChangeRequest request) {

        adminMemberService.changeMemberGrade(memberId, request.gradeId(), details.getAdmin().getId());
        return SuccessResponse.of(null);
    }
}
