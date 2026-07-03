package com.example.freshmarket.admin.service;

import com.example.freshmarket.admin.dto.AdminLoginResponse;
import com.example.freshmarket.admin.dto.AdminRegisterRequest;
import com.example.freshmarket.admin.dto.AdminRegisterResponse;

public interface AdminAdminService {

    AdminLoginResponse login(String loginId, String password);

    AdminRegisterResponse register(AdminRegisterRequest request, Long adminId);

    // void changeRole(Long targetAdminId, AdminRole newRole, Long requesterId);

    void deleteAdmin(Long targetAdminId, Long requesterId);
}
