package com.example.freshmarket.modules.admin.dto;

import com.example.freshmarket.modules.admin.entity.AdminRole;
import com.example.freshmarket.modules.admin.entity.Admin;

public record AdminLoginResponse(Long adminId, String name, AdminRole role) {

    public static AdminLoginResponse from(Admin admin) {
        return new AdminLoginResponse(admin.getId(), admin.getName(), admin.getRole());
    }
}
