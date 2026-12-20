package com.danghung.ecommerce.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record UpdateStatusRequest(
        @NotNull(message = "INVALID_NULL") Boolean isActive,
        @Schema(description = "Required when updating a versioned record; use the version returned by its latest response")
        @PositiveOrZero(message = "INVALID_NON_NEGATIVE") Long version) {}
