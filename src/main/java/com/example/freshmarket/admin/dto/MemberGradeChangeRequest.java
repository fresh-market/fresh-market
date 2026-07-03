package com.example.freshmarket.admin.dto;

import jakarta.validation.constraints.NotNull;

public record MemberGradeChangeRequest(@NotNull Long gradeId) {
}
