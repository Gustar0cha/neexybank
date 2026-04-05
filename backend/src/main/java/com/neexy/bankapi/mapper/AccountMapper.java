package com.neexy.bankapi.mapper;

import com.neexy.bankapi.dto.account.AccountResponse;
import com.neexy.bankapi.dto.account.BalanceResponse;
import com.neexy.bankapi.entity.Account;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {

    private final UserMapper userMapper;

    public AccountMapper(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public AccountResponse toResponse(Account account) {
        if (account == null) {
            return null;
        }

        return AccountResponse.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .agency(account.getAgency())
                .balance(account.getBalance())
                .status(account.getStatus())
                .user(userMapper.toSummaryResponse(account.getUser()))
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .build();
    }

    public BalanceResponse toBalanceResponse(Account account) {
        return BalanceResponse.builder()
                .accountNumber(account.getAccountNumber())
                .balance(account.getBalance())
                .build();
    }
}
