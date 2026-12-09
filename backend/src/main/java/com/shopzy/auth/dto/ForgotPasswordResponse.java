package com.shopzy.auth.dto;

public record ForgotPasswordResponse(
        boolean emailProviderConfigured,
        String devResetCode,
        String notice
) {
}
