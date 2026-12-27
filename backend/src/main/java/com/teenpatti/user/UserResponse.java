package com.teenpatti.user;

public record UserResponse(
        Long id,
        String username,
        String email,
        UserStatus status
) {
}