package com.neexy.bankapp.model;

public record LoginRequest(
        String email,
        String password
) {
}
