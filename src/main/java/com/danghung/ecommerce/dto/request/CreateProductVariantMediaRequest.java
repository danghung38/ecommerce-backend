package com.danghung.ecommerce.dto.request;

import com.danghung.ecommerce.enums.MediaType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CreateProductVariantMediaRequest(
        @NotBlank(message = "INVALID_BLANK")
        @Size(max = 500, message = "CONTENT_TOO_LONG")
        String mediaUrl,

        @NotNull(message = "INVALID_NULL")
        MediaType mediaType,

        @PositiveOrZero(message = "INVALID_NON_NEGATIVE")
        Integer sortOrder
) {}