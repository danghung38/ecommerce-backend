package com.danghung.ecommerce.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddToCartRequest(
        @NotBlank(message = "INVALID_BLANK") String productVariantId,
        @NotNull(message = "INVALID_NULL") @Positive(message = "INVALID_POSITIVE") Integer quantity) {}
