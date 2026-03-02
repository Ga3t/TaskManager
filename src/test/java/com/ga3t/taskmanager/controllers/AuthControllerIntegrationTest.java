package com.ga3t.taskmanager.controllers;

import com.ga3t.taskmanager.dto.LoginRequest;
import com.ga3t.taskmanager.dto.RegisterRequest;
import com.ga3t.taskmanager.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    private String toJson(String username, String email, String password) {
        return String.format(
                "{\"username\":\"%s\",\"email\":\"%s\",\"password\":\"%s\"}",
                username, email, password
        );
    }

    private String toLoginJson(String username, String password) {
        return String.format(
                "{\"username\":\"%s\",\"password\":\"%s\"}",
                username, password
        );
    }

    @Test
    @DisplayName("POST /auth/register - success")
    void register_WhenValidRequest_ReturnsToken() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson("testuser", "test@example.com", "password123")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }

    @Test
    @DisplayName("POST /auth/register - validation error")
    void register_WhenInvalidRequest_ReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson("ab", "invalid-email", "123")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /auth/register - username already exists")
    void register_WhenUsernameExists_ReturnsConflict() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson("testuser", "test@example.com", "password123")))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson("testuser", "other@example.com", "password123")))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("POST /auth/login - success")
    void login_WhenValidCredentials_ReturnsToken() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson("testuser", "test@example.com", "password123")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toLoginJson("testuser", "password123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.username").value("testuser"));
    }

    @Test
    @DisplayName("POST /auth/login - invalid credentials")
    void login_WhenInvalidCredentials_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toLoginJson("wronguser", "wrongpassword")))
                .andExpect(status().isUnauthorized());
    }
}