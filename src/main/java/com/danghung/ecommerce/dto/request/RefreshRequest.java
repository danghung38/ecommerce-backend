package com.danghung.ecommerce.dto.request;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(@NotBlank(message = "INVALID_BLANK") String refreshToken) {
}
