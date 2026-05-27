package com.atm;

public record AuthResponse(
        String token,
        String username,
        Role role,
        Long userId
) {}
