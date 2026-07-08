package com.example.freshmarket.modules.admin.dto;

import jakarta.validation.constraints.NotNull;

public record MemberGradeChangeRequest(@NotNull Long gradeId) {
}
