package com.neexy.bankapi.service.impl;

import com.neexy.bankapi.dto.auth.AuthResponse;
import com.neexy.bankapi.dto.auth.LoginRequest;
import com.neexy.bankapi.dto.auth.RegisterRequest;
import com.neexy.bankapi.entity.Account;
import com.neexy.bankapi.entity.User;
import com.neexy.bankapi.enumeration.Role;
import com.neexy.bankapi.exception.ConflictException;
import com.neexy.bankapi.exception.InvalidCredentialsException;
import com.neexy.bankapi.mapper.UserMapper;
import com.neexy.bankapi.repository.UserRepository;
import com.neexy.bankapi.security.JwtService;
import com.neexy.bankapi.service.AuthService;
import com.neexy.bankapi.util.AccountNumberGenerator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AccountNumberGenerator accountNumberGenerator;
    private final UserMapper userMapper;

    public AuthServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AccountNumberGenerator accountNumberGenerator,
            UserMapper userMapper
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.accountNumberGenerator = accountNumberGenerator;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("Email is already in use");
        }

        Account account = Account.builder()
                .accountNumber(accountNumberGenerator.generateAccountNumber())
                .agency(accountNumberGenerator.getDefaultAgency())
                .balance(BigDecimal.ZERO)
                .build();

        User user = User.builder()
                .fullName(request.fullName().trim())
                .email(request.email().trim().toLowerCase())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .build();

        user.setAccount(account);

        User savedUser = userRepository.save(user);
        String accessToken = jwtService.generateAccessToken(savedUser);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenExpiration())
                .user(userMapper.toSummaryResponse(savedUser))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        return AuthResponse.builder()
                .accessToken(jwtService.generateAccessToken(user))
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenExpiration())
                .user(userMapper.toSummaryResponse(user))
                .build();
    }
}
