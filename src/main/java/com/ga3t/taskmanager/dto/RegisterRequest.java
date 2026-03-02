package com.ga3t.taskmanager.dto;

public record RegisterRequest(
        String username,
        String email,
        String password
) {
}
