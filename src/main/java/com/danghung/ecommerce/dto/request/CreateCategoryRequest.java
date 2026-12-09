package com.danghung.ecommerce.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCategoryRequest(
        @NotBlank(message = "INVALID_BLANK")
        @Size(max = 150, message = "CONTENT_TOO_LONG")
        String name,
        String description,
        String parentId) {}
