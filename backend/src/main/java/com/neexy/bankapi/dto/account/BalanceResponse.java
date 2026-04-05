package com.neexy.bankapi.dto.account;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record BalanceResponse(
        String accountNumber,
        BigDecimal balance
) {
}
