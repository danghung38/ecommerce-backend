package com.danghung.ecommerce.dto.request;

import com.danghung.ecommerce.validator.PhoneNumber;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "INVALID_BLANK")
        @Email(message = "INVALID_EMAIL")
        @Size(max = 254, message = "CONTENT_TOO_LONG")
        String email,

        @NotBlank(message = "INVALID_BLANK")
        @PhoneNumber
        String phone,

        @NotBlank(message = "INVALID_BLANK")
        @Size(min = 8, message = "INVALID_PASSWORD")
        String password,

        @NotBlank(message = "INVALID_NAME")
        @Size(max = 150, message = "CONTENT_TOO_LONG")
        String fullName) {
}
