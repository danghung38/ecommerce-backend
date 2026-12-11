package com.danghung.ecommerce.dto.request;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(@NotBlank(message = "INVALID_BLANK") String refreshToken) {
}
