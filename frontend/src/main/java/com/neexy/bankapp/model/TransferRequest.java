package com.neexy.bankapp.model;

import java.math.BigDecimal;

public record TransferRequest(
        String destinationAccountNumber,
        BigDecimal amount,
        String description
) {
}
