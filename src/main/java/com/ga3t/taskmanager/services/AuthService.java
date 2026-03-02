package com.ga3t.taskmanager.services;

import com.ga3t.taskmanager.dto.AuthResponse;
import com.ga3t.taskmanager.dto.LoginRequest;
import com.ga3t.taskmanager.dto.RegisterRequest;
import org.springframework.stereotype.Service;

@Service
public interface AuthService {

    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
