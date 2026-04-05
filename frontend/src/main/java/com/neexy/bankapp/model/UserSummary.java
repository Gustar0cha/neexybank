package com.neexy.bankapp.model;

public record UserSummary(
        Long id,
        String fullName,
        String email,
        String role,
        String createdAt
) {
}
