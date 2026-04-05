package com.neexy.bankapi.dto.account;

import com.neexy.bankapi.dto.user.UserSummaryResponse;
import com.neexy.bankapi.enumeration.AccountStatus;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Builder
public record AccountResponse(
        Long id,
        String accountNumber,
        String agency,
        BigDecimal balance,
        AccountStatus status,
        UserSummaryResponse user,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
