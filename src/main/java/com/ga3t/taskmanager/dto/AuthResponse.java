package com.ga3t.taskmanager.dto;

public record AuthResponse(
        String token,
        String username,
        String email,
        String Role
) {
}
