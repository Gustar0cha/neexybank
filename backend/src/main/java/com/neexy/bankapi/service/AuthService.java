package com.neexy.bankapi.service;

import com.neexy.bankapi.dto.auth.AuthResponse;
import com.neexy.bankapi.dto.auth.LoginRequest;
import com.neexy.bankapi.dto.auth.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
