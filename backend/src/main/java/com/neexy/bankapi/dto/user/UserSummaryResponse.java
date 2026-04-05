package com.neexy.bankapi.dto.user;

import com.neexy.bankapi.enumeration.Role;
import lombok.Builder;

import java.time.OffsetDateTime;

@Builder
public record UserSummaryResponse(
        Long id,
        String fullName,
        String email,
        Role role,
        OffsetDateTime createdAt
) {
}
