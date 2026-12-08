package com.danghung.ecommerce.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank(message = "INVALID_BLANK")
        String oldPassword,

        @NotBlank(message = "INVALID_BLANK")
        @Size(min = 8, message = "INVALID_PASSWORD")
        String newPassword) {
}
