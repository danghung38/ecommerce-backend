package com.danghung.ecommerce.dto.request;

import com.danghung.ecommerce.validator.PhoneNumber;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateAddressRequest(
        @NotBlank(message = "INVALID_BLANK") @Size(max = 150, message = "CONTENT_TOO_LONG") String recipientName,
        @NotBlank(message = "INVALID_BLANK") @PhoneNumber @Size(max = 32, message = "CONTENT_TOO_LONG") String recipientPhone,
        @NotBlank(message = "INVALID_BLANK") @Size(max = 120, message = "CONTENT_TOO_LONG") String province,
        @NotBlank(message = "INVALID_BLANK") @Size(max = 120, message = "CONTENT_TOO_LONG") String ward,
        @NotBlank(message = "INVALID_BLANK") @Size(max = 255, message = "CONTENT_TOO_LONG") String addressLine,
        Boolean isDefault) {}
