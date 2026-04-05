package com.neexy.bankapp.model;

public record RegisterRequest(
        String fullName,
        String email,
        String password
) {
}
