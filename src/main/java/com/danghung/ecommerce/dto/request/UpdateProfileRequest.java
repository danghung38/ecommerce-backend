package com.danghung.ecommerce.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank(message = "INVALID_NAME")
        @Size(max = 150, message = "CONTENT_TOO_LONG")
        String fullName) {
    public UpdateProfileRequest {
        if (fullName != null) fullName = fullName.trim();
    }
}
