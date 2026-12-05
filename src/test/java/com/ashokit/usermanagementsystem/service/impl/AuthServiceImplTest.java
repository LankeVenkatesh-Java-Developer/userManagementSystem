package com.ashokit.usermanagementsystem.service.impl;

import com.ashokit.usermanagementsystem.dto.request.LoginRequest;
import com.ashokit.usermanagementsystem.dto.request.RegisterRequest;
import com.ashokit.usermanagementsystem.dto.response.AuthResponse;
import com.ashokit.usermanagementsystem.entity.Counsellor;
import com.ashokit.usermanagementsystem.exception.AccountDisabledException;
import com.ashokit.usermanagementsystem.exception.DuplicateEmailException;
import com.ashokit.usermanagementsystem.exception.InvalidCredentialsException;
import com.ashokit.usermanagementsystem.repository.CounsellorRepository;
import com.ashokit.usermanagementsystem.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private CounsellorRepository counsellorRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    private AuthServiceImpl authService;

    private RegisterRequest registerRequest;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(counsellorRepository, passwordEncoder,
                authenticationManager, jwtService, "auth_token", false);

        registerRequest = new RegisterRequest();
        registerRequest.setName("Venkatesh");
        registerRequest.setEmail("venkatesh@example.com");
        registerRequest.setPassword("StrongPassword123");
        registerRequest.setConfirmPassword("StrongPassword123");
        registerRequest.setPhone("9876543210");
    }

    @Test
    void register_success() {
        when(counsellorRepository.existsByEmailIgnoreCase("venkatesh@example.com")).thenReturn(false);
        when(passwordEncoder.encode("StrongPassword123")).thenReturn("$2a$10$hashed");
        when(counsellorRepository.save(any(Counsellor.class))).thenAnswer(inv -> inv.getArgument(0));

        authService.register(registerRequest);

        ArgumentCaptor<Counsellor> captor = ArgumentCaptor.forClass(Counsellor.class);
        verify(counsellorRepository).save(captor.capture());
        Counsellor saved = captor.getValue();
        assertEquals("venkatesh@example.com", saved.getEmail());
        assertEquals("$2a$10$hashed", saved.getPassword());
        assertEquals(Counsellor.AccountStatus.ACTIVE.name(), saved.getStatus());
        assertNotEquals("StrongPassword123", saved.getPassword());
    }

    @Test
    void register_duplicateEmail_throwsConflict() {
        when(counsellorRepository.existsByEmailIgnoreCase("venkatesh@example.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> authService.register(registerRequest));
        verify(counsellorRepository, never()).save(any());
    }

    @Test
    void login_success_returnsTokenAndSetsCookie() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("venkatesh@example.com");
        loginRequest.setPassword("StrongPassword123");

        Counsellor counsellor = new Counsellor();
        counsellor.setId(1L);
        counsellor.setEmail("venkatesh@example.com");
        counsellor.setStatus(Counsellor.AccountStatus.ACTIVE.name());

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken("venkatesh@example.com", null));
        when(counsellorRepository.findByEmailIgnoreCase("venkatesh@example.com"))
                .thenReturn(Optional.of(counsellor));
        when(jwtService.generateToken(1L, "venkatesh@example.com")).thenReturn("jwt-token");
        when(jwtService.getExpirationMs()).thenReturn(900000L);

        MockHttpServletResponse response = new MockHttpServletResponse();
        AuthResponse authResponse = authService.login(loginRequest, response);

        assertEquals("jwt-token", authResponse.getAccessToken());
        assertEquals("Bearer", authResponse.getTokenType());
        assertEquals(900, authResponse.getExpiresIn());
        assertNotNull(response.getHeader("Set-Cookie"));
        assertTrue(response.getHeader("Set-Cookie").contains("auth_token=jwt-token"));
        assertTrue(response.getHeader("Set-Cookie").contains("HttpOnly"));
        assertNotNull(counsellor.getLastLoginAt());
    }

    @Test
    void login_wrongPassword_throwsInvalidCredentials() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("venkatesh@example.com");
        loginRequest.setPassword("wrong");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(loginRequest, new MockHttpServletResponse()));
    }

    @Test
    void login_unknownEmail_throwsInvalidCredentials() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("unknown@example.com");
        loginRequest.setPassword("whatever123");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(loginRequest, new MockHttpServletResponse()));
    }

    @Test
    void login_disabledAccount_throwsAccountDisabled() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("venkatesh@example.com");
        loginRequest.setPassword("StrongPassword123");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new DisabledException("Account disabled"));

        assertThrows(AccountDisabledException.class,
                () -> authService.login(loginRequest, new MockHttpServletResponse()));
    }

    @Test
    void logout_clearsCookie() {
        MockHttpServletResponse response = new MockHttpServletResponse();
        authService.logout(response);

        String cookie = response.getHeader("Set-Cookie");
        assertNotNull(cookie);
        assertTrue(cookie.contains("auth_token="));
        assertTrue(cookie.contains("Max-Age=0"));
    }
}
