package com.neexy.bankapp.model;

import java.math.BigDecimal;

public record AccountResponse(
        Long id,
        String accountNumber,
        String agency,
        BigDecimal balance,
        String status,
        UserSummary user,
        String createdAt,
        String updatedAt
) {
}
