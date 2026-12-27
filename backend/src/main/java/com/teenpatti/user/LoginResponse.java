package com.teenpatti.user;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {}