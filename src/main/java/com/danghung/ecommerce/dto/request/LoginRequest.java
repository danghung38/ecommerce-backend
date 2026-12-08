package com.danghung.ecommerce.dto.request;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "INVALID_BLANK")
        String identifier,

        @NotBlank(message = "INVALID_BLANK")
        String password) {}
