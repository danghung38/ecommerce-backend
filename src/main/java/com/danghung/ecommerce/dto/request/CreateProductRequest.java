package com.danghung.ecommerce.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateProductRequest(
        @NotBlank(message = "INVALID_BLANK") String categoryId,
        @NotBlank(message = "INVALID_BLANK") @Size(max = 255, message = "CONTENT_TOO_LONG") String name,
        String description,
        @Size(max = 500, message = "CONTENT_TOO_LONG") String thumbnailUrl) {}
