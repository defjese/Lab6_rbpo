package com.example.l2_rbpo.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(
        @NotBlank(message = "refreshToken обязателен") String refreshToken
) {
}