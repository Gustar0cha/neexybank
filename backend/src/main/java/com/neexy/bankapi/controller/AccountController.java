package com.neexy.bankapi.controller;

import com.neexy.bankapi.dto.account.AccountResponse;
import com.neexy.bankapi.dto.account.BalanceResponse;
import com.neexy.bankapi.dto.account.DepositRequest;
import com.neexy.bankapi.dto.account.TransferRequest;
import com.neexy.bankapi.dto.account.WithdrawRequest;
import com.neexy.bankapi.dto.common.ApiResponse;
import com.neexy.bankapi.dto.common.PageResponse;
import com.neexy.bankapi.dto.transaction.TransactionResponse;
import com.neexy.bankapi.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/accounts/me")
@Tag(name = "Accounts", description = "Authenticated banking operations")
@SecurityRequirement(name = "bearerAuth")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    @Operation(summary = "Get authenticated user account details")
    public ResponseEntity<ApiResponse<AccountResponse>> getMyAccount(Authentication authentication) {
        AccountResponse response = accountService.getMyAccount(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Account retrieved successfully", response));
    }

    @GetMapping("/balance")
    @Operation(summary = "Get authenticated user account balance")
    public ResponseEntity<ApiResponse<BalanceResponse>> getMyBalance(Authentication authentication) {
        BalanceResponse response = accountService.getMyBalance(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Balance retrieved successfully", response));
    }

    @PostMapping("/deposit")
    @Operation(summary = "Deposit money into the authenticated user account")
    public ResponseEntity<ApiResponse<TransactionResponse>> deposit(
            Authentication authentication,
            @Valid @RequestBody DepositRequest request
    ) {
        TransactionResponse response = accountService.deposit(authentication.getName(), request);
        return ResponseEntity.ok(ApiResponse.success("Deposit completed successfully", response));
    }

    @PostMapping("/withdraw")
    @Operation(summary = "Withdraw money from the authenticated user account")
    public ResponseEntity<ApiResponse<TransactionResponse>> withdraw(
            Authentication authentication,
            @Valid @RequestBody WithdrawRequest request
    ) {
        TransactionResponse response = accountService.withdraw(authentication.getName(), request);
        return ResponseEntity.ok(ApiResponse.success("Withdrawal completed successfully", response));
    }

    @PostMapping("/transfer")
    @Operation(summary = "Transfer money from the authenticated user account to another account")
    public ResponseEntity<ApiResponse<TransactionResponse>> transfer(
            Authentication authentication,
            @Valid @RequestBody TransferRequest request
    ) {
        TransactionResponse response = accountService.transfer(authentication.getName(), request);
        return ResponseEntity.ok(ApiResponse.success("Transfer completed successfully", response));
    }

    @GetMapping("/statement")
    @Operation(summary = "Get paginated account statement for the authenticated user")
    public ResponseEntity<ApiResponse<PageResponse<TransactionResponse>>> getStatement(
            Authentication authentication,
            @Parameter(description = "Page number, starting at 0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        PageResponse<TransactionResponse> response = accountService.getStatement(authentication.getName(), pageable);
        return ResponseEntity.ok(ApiResponse.success("Statement retrieved successfully", response));
    }
}
