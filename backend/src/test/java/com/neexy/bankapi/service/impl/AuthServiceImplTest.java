package com.neexy.bankapi.service.impl;

import com.neexy.bankapi.dto.auth.AuthResponse;
import com.neexy.bankapi.dto.auth.LoginRequest;
import com.neexy.bankapi.dto.auth.RegisterRequest;
import com.neexy.bankapi.dto.user.UserSummaryResponse;
import com.neexy.bankapi.entity.User;
import com.neexy.bankapi.enumeration.Role;
import com.neexy.bankapi.exception.ConflictException;
import com.neexy.bankapi.exception.InvalidCredentialsException;
import com.neexy.bankapi.mapper.UserMapper;
import com.neexy.bankapi.repository.UserRepository;
import com.neexy.bankapi.security.JwtService;
import com.neexy.bankapi.util.AccountNumberGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AccountNumberGenerator accountNumberGenerator;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private AuthServiceImpl authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest("Gustavo Rocha", "gustavo@example.com", "Senha123");
        loginRequest = new LoginRequest("gustavo@example.com", "Senha123");
    }

    @Test
    void shouldRegisterUserAndCreateDefaultAccount() {
        when(userRepository.existsByEmailIgnoreCase(registerRequest.email())).thenReturn(false);
        when(passwordEncoder.encode(registerRequest.password())).thenReturn("hashed-password");
        when(accountNumberGenerator.generateAccountNumber()).thenReturn("12345678");
        when(accountNumberGenerator.getDefaultAgency()).thenReturn("0001");
        when(jwtService.generateAccessToken(any(User.class))).thenReturn("jwt-token");
        when(jwtService.getAccessTokenExpiration()).thenReturn(3600000L);

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            ReflectionTestUtils.setField(user, "id", 1L);
            return user;
        });

        when(userMapper.toSummaryResponse(any(User.class))).thenReturn(
                UserSummaryResponse.builder()
                        .id(1L)
                        .fullName("Gustavo Rocha")
                        .email("gustavo@example.com")
                        .role(Role.USER)
                        .build()
        );

        AuthResponse response = authService.register(registerRequest);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();

        assertThat(savedUser.getEmail()).isEqualTo("gustavo@example.com");
        assertThat(savedUser.getPassword()).isEqualTo("hashed-password");
        assertThat(savedUser.getRole()).isEqualTo(Role.USER);
        assertThat(savedUser.getAccount()).isNotNull();
        assertThat(savedUser.getAccount().getAccountNumber()).isEqualTo("12345678");
        assertThat(savedUser.getAccount().getAgency()).isEqualTo("0001");
        assertThat(response.accessToken()).isEqualTo("jwt-token");
    }

    @Test
    void shouldThrowConflictWhenEmailAlreadyExists() {
        when(userRepository.existsByEmailIgnoreCase(registerRequest.email())).thenReturn(true);

        assertThatThrownBy(() -> authService.register(registerRequest))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Email is already in use");
    }

    @Test
    void shouldLoginSuccessfullyWithValidCredentials() {
        User user = User.builder()
                .fullName("Gustavo Rocha")
                .email("gustavo@example.com")
                .password("hashed-password")
                .role(Role.USER)
                .build();

        when(userRepository.findByEmailIgnoreCase(loginRequest.email())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(loginRequest.password(), "hashed-password")).thenReturn(true);
        when(jwtService.generateAccessToken(user)).thenReturn("jwt-token");
        when(jwtService.getAccessTokenExpiration()).thenReturn(3600000L);
        when(userMapper.toSummaryResponse(user)).thenReturn(
                UserSummaryResponse.builder()
                        .id(1L)
                        .fullName("Gustavo Rocha")
                        .email("gustavo@example.com")
                        .role(Role.USER)
                        .build()
        );

        AuthResponse response = authService.login(loginRequest);

        assertThat(response.accessToken()).isEqualTo("jwt-token");
        assertThat(response.user().email()).isEqualTo("gustavo@example.com");
    }

    @Test
    void shouldThrowWhenPasswordIsInvalid() {
        User user = User.builder()
                .email("gustavo@example.com")
                .password("hashed-password")
                .role(Role.USER)
                .build();

        when(userRepository.findByEmailIgnoreCase(loginRequest.email())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(loginRequest.password(), "hashed-password")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid email or password");
    }
}
