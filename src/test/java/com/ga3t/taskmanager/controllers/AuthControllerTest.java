package com.ga3t.taskmanager.controllers;

import com.ga3t.taskmanager.dto.AuthResponse;
import com.ga3t.taskmanager.dto.LoginRequest;
import com.ga3t.taskmanager.dto.RegisterRequest;
import com.ga3t.taskmanager.exception.GlobalExceptionHandler;
import com.ga3t.taskmanager.exception.UserAlreadyExistsException;
import com.ga3t.taskmanager.security.JwtAuthenticationFilter;
import com.ga3t.taskmanager.services.AuthService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtAuthenticationFilter.class))
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    private String registerJson(String username, String email, String password) {
        return String.format(
                "{\"username\":\"%s\",\"email\":\"%s\",\"password\":\"%s\"}",
                username, email, password
        );
    }

    private String loginJson(String username, String password) {
        return String.format(
                "{\"username\":\"%s\",\"password\":\"%s\"}",
                username, password
        );
    }

    @Test
    @DisplayName("POST /auth/register - success")
    void register_WhenValidRequest_ReturnsCreated() throws Exception {
        AuthResponse response = new AuthResponse("jwt-token", "testuser", "test@example.com", "USER");

        when(authService.register(any(RegisterRequest.class))).thenReturn(response);

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("testuser", "test@example.com", "password123")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }

    @Test
    @DisplayName("POST /auth/register - username exists")
    void register_WhenUsernameExists_ReturnsConflict() throws Exception {
        when(authService.register(any(RegisterRequest.class)))
                .thenThrow(new UserAlreadyExistsException("Username already exists"));

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("testuser", "test@example.com", "password123")))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("POST /auth/register - validation error (short username)")
    void register_WhenShortUsername_ReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("ab", "test@example.com", "password123")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /auth/register - validation error (invalid email)")
    void register_WhenInvalidEmail_ReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("testuser", "invalid-email", "password123")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /auth/register - validation error (short password)")
    void register_WhenShortPassword_ReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("testuser", "test@example.com", "123")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /auth/login - success")
    void login_WhenValidCredentials_ReturnsOk() throws Exception {
        AuthResponse response = new AuthResponse("jwt-token", "testuser", "test@example.com", "USER");

        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("testuser", "password123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.username").value("testuser"));
    }

    @Test
    @DisplayName("POST /auth/login - invalid credentials")
    void login_WhenInvalidCredentials_ReturnsUnauthorized() throws Exception {
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("testuser", "wrongpassword")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /auth/login - validation error (blank username)")
    void login_WhenBlankUsername_ReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("", "password123")))
                .andExpect(status().isBadRequest());
    }
}