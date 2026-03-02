package com.ga3t.taskmanager.services;

import com.ga3t.taskmanager.dto.AuthResponse;
import com.ga3t.taskmanager.dto.LoginRequest;
import com.ga3t.taskmanager.dto.RegisterRequest;
import com.ga3t.taskmanager.entity.Role;
import com.ga3t.taskmanager.entity.UserEntity;
import com.ga3t.taskmanager.exception.UserAlreadyExistsException;
import com.ga3t.taskmanager.exception.UserNotFoundException;
import com.ga3t.taskmanager.repository.UserRepository;
import com.ga3t.taskmanager.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService{

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Override
    public AuthResponse register(RegisterRequest request) {

        if(userRepository.existsByUsername(request.username())){
            throw new UserAlreadyExistsException("Username already exists");
        }

        if(userRepository.existsByEmail(request.email())){
            throw new UserAlreadyExistsException("Email already exists");
        }

        UserEntity user = new UserEntity();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);

        UserEntity savedUser = userRepository.save(user);

        String token= jwtService.generateToken(savedUser.getId(), savedUser.getUsername());

        return new AuthResponse(
                token,
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getRole().name()
        );
    }

    @Override
    public AuthResponse login(LoginRequest request) {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.username(),
                            request.password()
                    )
            );


        UserEntity user = userRepository.findByUsername(request.username())
                .orElseThrow(()->new UserNotFoundException("User not found"));
        String token = jwtService.generateToken(user.getId(), user.getUsername());

        return new AuthResponse(
                token,
                user.getUsername(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}
