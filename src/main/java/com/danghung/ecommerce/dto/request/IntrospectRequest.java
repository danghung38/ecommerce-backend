package com.danghung.ecommerce.dto.request;

import jakarta.validation.constraints.NotBlank;

public record IntrospectRequest(@NotBlank(message = "INVALID_BLANK") String token) {
}
