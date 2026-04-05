package com.neexy.bankapi.service;

import com.neexy.bankapi.dto.account.AccountResponse;
import com.neexy.bankapi.dto.account.BalanceResponse;
import com.neexy.bankapi.dto.account.DepositRequest;
import com.neexy.bankapi.dto.account.TransferRequest;
import com.neexy.bankapi.dto.account.WithdrawRequest;
import com.neexy.bankapi.dto.common.PageResponse;
import com.neexy.bankapi.dto.transaction.TransactionResponse;
import org.springframework.data.domain.Pageable;

public interface AccountService {

    AccountResponse getMyAccount(String userEmail);

    BalanceResponse getMyBalance(String userEmail);

    TransactionResponse deposit(String userEmail, DepositRequest request);

    TransactionResponse withdraw(String userEmail, WithdrawRequest request);

    TransactionResponse transfer(String userEmail, TransferRequest request);

    PageResponse<TransactionResponse> getStatement(String userEmail, Pageable pageable);
}
