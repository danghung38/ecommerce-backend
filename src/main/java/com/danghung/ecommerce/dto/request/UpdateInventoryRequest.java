package com.danghung.ecommerce.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record UpdateInventoryRequest(
        @NotNull(message = "INVALID_NULL")
        @PositiveOrZero(message = "INVALID_NON_NEGATIVE")
        Integer quantityInStock
) {}