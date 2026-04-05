package com.neexy.bankapp.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.neexy.bankapp.http.ApiClient;
import com.neexy.bankapp.model.AccountResponse;
import com.neexy.bankapp.model.ApiResponse;
import com.neexy.bankapp.model.AuthResponse;
import com.neexy.bankapp.model.BalanceResponse;
import com.neexy.bankapp.model.DepositRequest;
import com.neexy.bankapp.model.LoginRequest;
import com.neexy.bankapp.model.PageResponse;
import com.neexy.bankapp.model.RegisterRequest;
import com.neexy.bankapp.model.TransactionResponse;
import com.neexy.bankapp.model.TransferRequest;
import com.neexy.bankapp.model.WithdrawRequest;

public class BankApiService {

    private final ApiClient apiClient;

    public BankApiService() {
        this.apiClient = new ApiClient();
    }

    public ApiResponse<AuthResponse> register(RegisterRequest request) {
        return apiClient.post("/api/v1/auth/register", request, null, new TypeReference<>() {
        });
    }

    public ApiResponse<AuthResponse> login(LoginRequest request) {
        return apiClient.post("/api/v1/auth/login", request, null, new TypeReference<>() {
        });
    }

    public ApiResponse<AccountResponse> getMyAccount(String token) {
        return apiClient.get("/api/v1/accounts/me", token, new TypeReference<>() {
        });
    }

    public ApiResponse<BalanceResponse> getMyBalance(String token) {
        return apiClient.get("/api/v1/accounts/me/balance", token, new TypeReference<>() {
        });
    }

    public ApiResponse<TransactionResponse> deposit(String token, DepositRequest request) {
        return apiClient.post("/api/v1/accounts/me/deposit", request, token, new TypeReference<>() {
        });
    }

    public ApiResponse<TransactionResponse> withdraw(String token, WithdrawRequest request) {
        return apiClient.post("/api/v1/accounts/me/withdraw", request, token, new TypeReference<>() {
        });
    }

    public ApiResponse<TransactionResponse> transfer(String token, TransferRequest request) {
        return apiClient.post("/api/v1/accounts/me/transfer", request, token, new TypeReference<>() {
        });
    }

    public ApiResponse<PageResponse<TransactionResponse>> getStatement(String token, int page, int size) {
        return apiClient.get("/api/v1/accounts/me/statement?page=" + page + "&size=" + size, token, new TypeReference<>() {
        });
    }
}
