package com.danghung.ecommerce.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UpdateCartItemRequest(
        @NotNull(message = "INVALID_NULL") @Positive(message = "INVALID_POSITIVE") Integer quantity) {}
