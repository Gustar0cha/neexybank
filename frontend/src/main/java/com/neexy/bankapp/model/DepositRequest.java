package com.neexy.bankapp.model;

import java.math.BigDecimal;

public record DepositRequest(
        BigDecimal amount,
        String description
) {
}
