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
import com.ashokit.usermanagementsystem.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    private final CounsellorRepository counsellorRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final String cookieName;
    private final boolean cookieSecure;

    public AuthServiceImpl(CounsellorRepository counsellorRepository,
                           PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager,
                           JwtService jwtService,
                           @Value("${app.jwt.cookie-name}") String cookieName,
                           @Value("${app.jwt.cookie-secure}") boolean cookieSecure) {
        this.counsellorRepository = counsellorRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.cookieName = cookieName;
        this.cookieSecure = cookieSecure;
    }

    @Override
    @Transactional
    public void register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();

        if (counsellorRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmailException("An account with this email address already exists");
        }

        Counsellor counsellor = new Counsellor();
        counsellor.setName(request.getName().trim());
        counsellor.setEmail(email);
        counsellor.setPhone(request.getPhone().trim());
        counsellor.setPassword(passwordEncoder.encode(request.getPassword()));
        counsellor.setStatus(Counsellor.AccountStatus.ACTIVE.name());

        try {
            counsellorRepository.save(counsellor);
        } catch (DataIntegrityViolationException ex) {
            // Handles the race condition where two registrations pass the
            // uniqueness check simultaneously.
            throw new DuplicateEmailException("An account with this email address already exists");
        }
        log.info("New counsellor registered: {}", email);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request, HttpServletResponse response) {
        String email = request.getEmail().trim().toLowerCase();

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.getPassword()));
        } catch (DisabledException ex) {
            throw new AccountDisabledException("This account has been disabled. Please contact support.");
        } catch (BadCredentialsException ex) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        Counsellor counsellor = counsellorRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        counsellor.setLastLoginAt(LocalDateTime.now());
        counsellorRepository.save(counsellor);

        String token = jwtService.generateToken(counsellor.getId(), counsellor.getEmail());
        setAuthCookie(response, token, (int) (jwtService.getExpirationMs() / 1000));

        AuthResponse authResponse = new AuthResponse();
        authResponse.setAccessToken(token);
        authResponse.setTokenType("Bearer");
        authResponse.setExpiresIn(jwtService.getExpirationMs() / 1000);
        return authResponse;
    }

    @Override
    public void logout(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(cookieName, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .sameSite("Strict")
                .maxAge(0)
                .build();
        response.addHeader("Set-Cookie", cookie.toString());
    }

    private void setAuthCookie(HttpServletResponse response, String token, int maxAgeSeconds) {
        ResponseCookie cookie = ResponseCookie.from(cookieName, token)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .sameSite("Strict")
                .maxAge(maxAgeSeconds)
                .build();
        response.addHeader("Set-Cookie", cookie.toString());
    }
}
