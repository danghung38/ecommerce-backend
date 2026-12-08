package com.danghung.ecommerce.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmailRequest(@NotBlank(message = "INVALID_BLANK")
                           @Email(message = "INVALID_EMAIL")
                           String email) {
}
