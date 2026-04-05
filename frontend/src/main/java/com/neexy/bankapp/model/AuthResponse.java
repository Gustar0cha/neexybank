package com.neexy.bankapp.model;

public record AuthResponse(
        String accessToken,
        String tokenType,
        Long expiresIn,
        UserSummary user
) {
}
