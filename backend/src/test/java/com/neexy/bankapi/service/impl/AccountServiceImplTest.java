package com.neexy.bankapi.service.impl;

import com.neexy.bankapi.dto.account.DepositRequest;
import com.neexy.bankapi.dto.account.TransferRequest;
import com.neexy.bankapi.dto.account.WithdrawRequest;
import com.neexy.bankapi.dto.common.PageResponse;
import com.neexy.bankapi.dto.transaction.TransactionResponse;
import com.neexy.bankapi.entity.Account;
import com.neexy.bankapi.entity.Transaction;
import com.neexy.bankapi.entity.User;
import com.neexy.bankapi.enumeration.AccountStatus;
import com.neexy.bankapi.enumeration.Role;
import com.neexy.bankapi.enumeration.TransactionType;
import com.neexy.bankapi.exception.InsufficientBalanceException;
import com.neexy.bankapi.mapper.AccountMapper;
import com.neexy.bankapi.mapper.TransactionMapper;
import com.neexy.bankapi.repository.AccountRepository;
import com.neexy.bankapi.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountMapper accountMapper;

    @Mock
    private TransactionMapper transactionMapper;

    @InjectMocks
    private AccountServiceImpl accountService;

    private Account account;

    @BeforeEach
    void setUp() {
        User user = User.builder()
                .fullName("Gustavo Rocha")
                .email("gustavo@example.com")
                .password("hashed")
                .role(Role.USER)
                .build();

        account = Account.builder()
                .accountNumber("12345678")
                .agency("0001")
                .balance(new BigDecimal("100.00"))
                .status(AccountStatus.ATIVA)
                .user(user)
                .build();

        ReflectionTestUtils.setField(account, "id", 1L);
    }

    @Test
    void shouldDepositSuccessfully() {
        DepositRequest request = new DepositRequest(new BigDecimal("50.00"), "Salario");

        when(accountRepository.findWithLockByUserEmailIgnoreCase("gustavo@example.com")).thenReturn(Optional.of(account));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionMapper.toResponse(any(Transaction.class))).thenReturn(
                TransactionResponse.builder()
                        .type(TransactionType.DEPOSITO)
                        .amount(new BigDecimal("50.00"))
                        .destinationAccountNumber("12345678")
                        .build()
        );

        TransactionResponse response = accountService.deposit("gustavo@example.com", request);

        assertThat(account.getBalance()).isEqualByComparingTo("150.00");
        assertThat(response.type()).isEqualTo(TransactionType.DEPOSITO);
    }

    @Test
    void shouldThrowWhenWithdrawHasInsufficientBalance() {
        WithdrawRequest request = new WithdrawRequest(new BigDecimal("150.00"), "Saque");
        when(accountRepository.findWithLockByUserEmailIgnoreCase("gustavo@example.com")).thenReturn(Optional.of(account));

        assertThatThrownBy(() -> accountService.withdraw("gustavo@example.com", request))
                .isInstanceOf(InsufficientBalanceException.class)
                .hasMessage("Insufficient balance to perform this operation");
    }

    @Test
    void shouldTransferSuccessfullyAndCreateTwoTransactions() {
        Account destinationAccount = Account.builder()
                .accountNumber("87654321")
                .agency("0001")
                .balance(new BigDecimal("20.00"))
                .status(AccountStatus.ATIVA)
                .user(User.builder().email("other@example.com").role(Role.USER).password("hashed").build())
                .build();

        ReflectionTestUtils.setField(destinationAccount, "id", 2L);

        when(accountRepository.findWithLockByUserEmailIgnoreCase("gustavo@example.com")).thenReturn(Optional.of(account));
        when(accountRepository.findWithLockByAccountNumber("87654321")).thenReturn(Optional.of(destinationAccount));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(transactionMapper.toResponse(any(Transaction.class))).thenReturn(
                TransactionResponse.builder()
                        .type(TransactionType.TRANSFERENCIA_SAIDA)
                        .amount(new BigDecimal("30.00"))
                        .sourceAccountNumber("12345678")
                        .destinationAccountNumber("87654321")
                        .build()
        );

        TransactionResponse response = accountService.transfer(
                "gustavo@example.com",
                new TransferRequest("87654321", new BigDecimal("30.00"), "Pix")
        );

        assertThat(account.getBalance()).isEqualByComparingTo("70.00");
        assertThat(destinationAccount.getBalance()).isEqualByComparingTo("50.00");
        assertThat(response.type()).isEqualTo(TransactionType.TRANSFERENCIA_SAIDA);
        verify(transactionRepository, times(2)).save(any(Transaction.class));
    }

    @Test
    void shouldReturnPaginatedStatement() {
        Transaction transaction = Transaction.builder()
                .type(TransactionType.DEPOSITO)
                .amount(new BigDecimal("10.00"))
                .destinationAccount(account)
                .build();

        when(accountRepository.findByUserEmailIgnoreCase("gustavo@example.com")).thenReturn(Optional.of(account));
        when(transactionRepository.findStatementByAccountId(1L, PageRequest.of(0, 10)))
                .thenReturn(new PageImpl<>(List.of(transaction), PageRequest.of(0, 10), 1));
        when(transactionMapper.toResponse(transaction)).thenReturn(
                TransactionResponse.builder()
                        .type(TransactionType.DEPOSITO)
                        .amount(new BigDecimal("10.00"))
                        .build()
        );

        PageResponse<TransactionResponse> response = accountService.getStatement("gustavo@example.com", PageRequest.of(0, 10));

        assertThat(response.content()).hasSize(1);
        assertThat(response.totalElements()).isEqualTo(1);
    }
}
