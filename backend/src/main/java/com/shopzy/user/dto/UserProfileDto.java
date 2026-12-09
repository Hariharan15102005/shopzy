package com.shopzy.user.dto;

import java.time.Instant;
import java.util.List;

public record UserProfileDto(
        Long id,
        String fullName,
        String email,
        String phone,
        boolean emailVerified,
        List<String> roles,
        Instant createdAt
) {
}
