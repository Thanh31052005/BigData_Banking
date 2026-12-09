package com.bigdata.banking.service;

import com.bigdata.banking.dto.request.LoginRequest;
import com.bigdata.banking.dto.request.RegisterRequest;
import com.bigdata.banking.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}