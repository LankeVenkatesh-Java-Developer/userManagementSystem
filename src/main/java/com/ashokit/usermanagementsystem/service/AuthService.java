package com.ashokit.usermanagementsystem.service;

import com.ashokit.usermanagementsystem.dto.request.LoginRequest;
import com.ashokit.usermanagementsystem.dto.request.RegisterRequest;
import com.ashokit.usermanagementsystem.dto.response.AuthResponse;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {

    void register(RegisterRequest request);

    AuthResponse login(LoginRequest request, HttpServletResponse response);

    void logout(HttpServletResponse response);
}
