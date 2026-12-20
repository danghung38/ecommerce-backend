package com.danghung.ecommerce.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductRequest(
        @NotBlank(message = "INVALID_BLANK") String categoryId,
        @NotBlank(message = "INVALID_BLANK") @Size(max = 255, message = "CONTENT_TOO_LONG") String name,
        String description,
        @Size(max = 500, message = "CONTENT_TOO_LONG") String thumbnailUrl,
        @Schema(description = "Required when updating a versioned record; use the version returned by its latest response")
        @PositiveOrZero(message = "INVALID_NON_NEGATIVE") Long version) {
    public ProductRequest {
        if (name != null) name = name.trim();
    }
}
