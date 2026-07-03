package com.example.freshmarket.admin.controller;

import com.example.freshmarket.admin.dto.AdminLoginRequest;
import com.example.freshmarket.admin.dto.AdminLoginResponse;
import com.example.freshmarket.admin.dto.AdminRegisterRequest;
import com.example.freshmarket.admin.dto.AdminRegisterResponse;
import com.example.freshmarket.admin.dto.MemberGradeChangeRequest;
import com.example.freshmarket.admin.service.AdminAdminService;
import com.example.freshmarket.admin.service.AdminMemberService;
import com.example.freshmarket.common.response.SuccessResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminAdminService adminService;
    private final AdminMemberService adminMemberService;

    // ============== Admin ==============

    @PostMapping("/login")
    public SuccessResponse<AdminLoginResponse> login(@RequestBody @Valid AdminLoginRequest request) {
        AdminLoginResponse response = adminService.login(request.loginId(), request.password());
        return SuccessResponse.of(response);
    }

    @PostMapping("/{superAdminId}")
    // Todo: Security 구현 전까지 Pathvariable로 superAdminId 받음
    public SuccessResponse<AdminRegisterResponse> register(
            @RequestBody @Valid AdminRegisterRequest request,
            @PathVariable Long superAdminId) {
        AdminRegisterResponse response = adminService.register(request, superAdminId);
        return SuccessResponse.of(response);
    }

    // 관리자 -> 관리자 역할 수정 애매해서 주석처리함
//    @PatchMapping("/{adminId}/role")
//    public SuccessResponse<Void> updateRole(@PathVariable Long adminId) {
//
//
//        return SuccessResponse.of(null);
//    }

    // Todo: Security 구현 전까지 Pathvariable로 superAdminId 받음
    @DeleteMapping("/{adminId}/{superAdminId}")
    public SuccessResponse<Void> deleteAdmin(@PathVariable Long adminId,
                            @PathVariable Long superAdminId) {

        adminService.deleteAdmin(adminId, superAdminId);

        return SuccessResponse.of(null);
    }

    // ============== Member ==============

    // Todo: Security 구현 전까지 Pathvariable로 adminId 받음
    @PatchMapping("/members/{memberId}/block/{adminId}")
    public SuccessResponse<Void> blockMember(@PathVariable Long memberId,
                                              @PathVariable Long adminId) {
        adminMemberService.blockMember(memberId, adminId);
        return SuccessResponse.of(null);
    }

    // Todo: Security 구현 전까지 Pathvariable로 adminId 받음
    @PatchMapping("/members/{memberId}/unblock/{adminId}")
    public SuccessResponse<Void> unBlockMember(@PathVariable Long memberId,
                                                @PathVariable Long adminId) {
        adminMemberService.unBlockMember(memberId, adminId);
        return SuccessResponse.of(null);
    }

    // Todo: Security 구현 전까지 Pathvariable로 adminId 받음
    @PatchMapping("/members/{memberId}/grade/{adminId}")
    public SuccessResponse<Void> changeMemberGrade(@PathVariable Long memberId,
                                                    @PathVariable Long adminId,
                                                    @RequestBody @Valid MemberGradeChangeRequest request) {
        adminMemberService.changeMemberGrade(memberId, request.gradeId(), adminId);
        return SuccessResponse.of(null);
    }
}
