package com.example.freshmarket.admin.entity;

public enum AdminRole {

    ADMIN,
    SUPER_ADMIN,
    ;

    public String toAuthority() {
        return "ROLE_" + name();
    }
}
