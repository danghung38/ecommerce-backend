package com.danghung.ecommerce.dto.request;

import jakarta.validation.constraints.NotBlank;

public record LogoutRequest(@NotBlank(message = "INVALID_BLANK") String refreshToken) {
}
