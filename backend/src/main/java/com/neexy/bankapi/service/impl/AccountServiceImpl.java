package com.neexy.bankapi.service.impl;

import com.neexy.bankapi.dto.account.AccountResponse;
import com.neexy.bankapi.dto.account.BalanceResponse;
import com.neexy.bankapi.dto.account.DepositRequest;
import com.neexy.bankapi.dto.account.TransferRequest;
import com.neexy.bankapi.dto.account.WithdrawRequest;
import com.neexy.bankapi.dto.common.PageResponse;
import com.neexy.bankapi.dto.transaction.TransactionResponse;
import com.neexy.bankapi.entity.Account;
import com.neexy.bankapi.entity.Transaction;
import com.neexy.bankapi.enumeration.AccountStatus;
import com.neexy.bankapi.enumeration.TransactionType;
import com.neexy.bankapi.exception.InsufficientBalanceException;
import com.neexy.bankapi.exception.InvalidAccountOperationException;
import com.neexy.bankapi.exception.ResourceNotFoundException;
import com.neexy.bankapi.mapper.AccountMapper;
import com.neexy.bankapi.mapper.TransactionMapper;
import com.neexy.bankapi.repository.AccountRepository;
import com.neexy.bankapi.repository.TransactionRepository;
import com.neexy.bankapi.service.AccountService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final AccountMapper accountMapper;
    private final TransactionMapper transactionMapper;

    public AccountServiceImpl(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            AccountMapper accountMapper,
            TransactionMapper transactionMapper
    ) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.accountMapper = accountMapper;
        this.transactionMapper = transactionMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getMyAccount(String userEmail) {
        return accountMapper.toResponse(findAccountByUserEmail(userEmail));
    }

    @Override
    @Transactional(readOnly = true)
    public BalanceResponse getMyBalance(String userEmail) {
        return accountMapper.toBalanceResponse(findAccountByUserEmail(userEmail));
    }

    @Override
    @Transactional
    public TransactionResponse deposit(String userEmail, DepositRequest request) {
        Account account = findLockedAccountByUserEmail(userEmail);
        validateAccountIsOperable(account);

        account.setBalance(account.getBalance().add(request.amount()));

        Transaction transaction = Transaction.builder()
                .type(TransactionType.DEPOSITO)
                .amount(request.amount())
                .description(resolveDescription(request.description(), "Deposito"))
                .destinationAccount(account)
                .build();

        accountRepository.save(account);
        Transaction savedTransaction = transactionRepository.save(transaction);

        return transactionMapper.toResponse(savedTransaction);
    }

    @Override
    @Transactional
    public TransactionResponse withdraw(String userEmail, WithdrawRequest request) {
        Account account = findLockedAccountByUserEmail(userEmail);
        validateAccountIsOperable(account);
        ensureSufficientBalance(account, request.amount());

        account.setBalance(account.getBalance().subtract(request.amount()));

        Transaction transaction = Transaction.builder()
                .type(TransactionType.SAQUE)
                .amount(request.amount())
                .description(resolveDescription(request.description(), "Saque"))
                .sourceAccount(account)
                .build();

        accountRepository.save(account);
        Transaction savedTransaction = transactionRepository.save(transaction);

        return transactionMapper.toResponse(savedTransaction);
    }

    @Override
    @Transactional
    public TransactionResponse transfer(String userEmail, TransferRequest request) {
        Account sourceAccount = findLockedAccountByUserEmail(userEmail);
        Account destinationAccount = accountRepository.findWithLockByAccountNumber(request.destinationAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Destination account not found"));

        validateAccountIsOperable(sourceAccount);
        validateAccountIsOperable(destinationAccount);

        if (sourceAccount.getId().equals(destinationAccount.getId())) {
            throw new InvalidAccountOperationException("Transfer to the same account is not allowed");
        }

        ensureSufficientBalance(sourceAccount, request.amount());

        sourceAccount.setBalance(sourceAccount.getBalance().subtract(request.amount()));
        destinationAccount.setBalance(destinationAccount.getBalance().add(request.amount()));

        String description = resolveDescription(request.description(), "Transfer");

        Transaction transferOut = Transaction.builder()
                .type(TransactionType.TRANSFERENCIA_SAIDA)
                .amount(request.amount())
                .description(description)
                .sourceAccount(sourceAccount)
                .destinationAccount(destinationAccount)
                .build();

        Transaction transferIn = Transaction.builder()
                .type(TransactionType.TRANSFERENCIA_ENTRADA)
                .amount(request.amount())
                .description(description)
                .sourceAccount(sourceAccount)
                .destinationAccount(destinationAccount)
                .build();

        accountRepository.save(sourceAccount);
        accountRepository.save(destinationAccount);
        Transaction savedTransferOut = transactionRepository.save(transferOut);
        transactionRepository.save(transferIn);

        return transactionMapper.toResponse(savedTransferOut);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TransactionResponse> getStatement(String userEmail, Pageable pageable) {
        Account account = findAccountByUserEmail(userEmail);

        Page<TransactionResponse> statementPage = transactionRepository.findStatementByAccountId(account.getId(), pageable)
                .map(transactionMapper::toResponse);

        return PageResponse.from(statementPage);
    }

    private Account findAccountByUserEmail(String userEmail) {
        return accountRepository.findByUserEmailIgnoreCase(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found for the authenticated user"));
    }

    private Account findLockedAccountByUserEmail(String userEmail) {
        return accountRepository.findWithLockByUserEmailIgnoreCase(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found for the authenticated user"));
    }

    private void validateAccountIsOperable(Account account) {
        if (account.getStatus() == AccountStatus.BLOQUEADA) {
            throw new InvalidAccountOperationException("Blocked accounts cannot perform operations");
        }

        if (account.getStatus() == AccountStatus.ENCERRADA) {
            throw new InvalidAccountOperationException("Closed accounts cannot perform operations");
        }
    }

    private void ensureSufficientBalance(Account account, BigDecimal amount) {
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance to perform this operation");
        }
    }

    private String resolveDescription(String description, String defaultDescription) {
        if (description == null || description.isBlank()) {
            return defaultDescription;
        }

        return description.trim();
    }
}
