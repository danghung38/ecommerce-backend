package com.danghung.ecommerce.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record VerifyEmailRequest(@NotBlank(message = "INVALID_BLANK")
                                 @Email(message = "INVALID_EMAIL")
                                 String email,

                                 @NotBlank(message = "INVALID_BLANK")
                                 @Pattern(regexp = "\\d{8}", message = "INVALID_VERIFY_KEY")
                                 String otp) {
}
