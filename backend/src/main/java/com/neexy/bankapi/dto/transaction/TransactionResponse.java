package com.neexy.bankapi.dto.transaction;

import com.neexy.bankapi.enumeration.TransactionType;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Builder
public record TransactionResponse(
        Long id,
        TransactionType type,
        BigDecimal amount,
        String description,
        String sourceAccountNumber,
        String destinationAccountNumber,
        OffsetDateTime createdAt
) {
}
