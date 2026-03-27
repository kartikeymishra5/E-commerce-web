package com.example.demo.dto.auth;

import com.example.demo.entity.Role;

public record AuthResponse(
        Long id,
        String name,
        String email,
        Role role,
        String tokenType,
        String accessToken) {
}
