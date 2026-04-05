package com.neexy.bankapp.model;

import java.math.BigDecimal;

public record BalanceResponse(
        String accountNumber,
        BigDecimal balance
) {
}
