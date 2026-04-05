package com.neexy.bankapi.dto.auth;

import com.neexy.bankapi.dto.user.UserSummaryResponse;
import lombok.Builder;

@Builder
public record AuthResponse(
        String accessToken,
        String tokenType,
        Long expiresIn,
        UserSummaryResponse user
) {
}
