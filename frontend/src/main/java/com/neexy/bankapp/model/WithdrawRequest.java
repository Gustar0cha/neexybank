package com.neexy.bankapp.model;

import java.math.BigDecimal;

public record WithdrawRequest(
        BigDecimal amount,
        String description
) {
}
