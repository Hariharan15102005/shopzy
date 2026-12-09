package com.shopzy.auth.dto;

import com.shopzy.user.dto.UserProfileDto;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds,
        UserProfileDto user
) {
}
