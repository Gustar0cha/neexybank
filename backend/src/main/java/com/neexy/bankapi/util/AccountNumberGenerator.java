package com.neexy.bankapi.util;

import com.neexy.bankapi.repository.AccountRepository;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class AccountNumberGenerator {

    private static final String DEFAULT_AGENCY = "0001";
    private static final int ACCOUNT_NUMBER_LENGTH = 8;
    private final SecureRandom secureRandom = new SecureRandom();
    private final AccountRepository accountRepository;

    public AccountNumberGenerator(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public String generateAccountNumber() {
        String accountNumber;

        do {
            accountNumber = generateNumericValue(ACCOUNT_NUMBER_LENGTH);
        } while (accountRepository.existsByAccountNumber(accountNumber));

        return accountNumber;
    }

    public String getDefaultAgency() {
        return DEFAULT_AGENCY;
    }

    private String generateNumericValue(int length) {
        StringBuilder builder = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            builder.append(secureRandom.nextInt(10));
        }

        return builder.toString();
    }
}
