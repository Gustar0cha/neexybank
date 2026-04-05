package com.neexy.bankapp.model;

import java.math.BigDecimal;

public record TransactionResponse(
        Long id,
        String type,
        BigDecimal amount,
        String description,
        String sourceAccountNumber,
        String destinationAccountNumber,
        String createdAt
) {
}
