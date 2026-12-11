package com.danghung.ecommerce.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

public record CreateProductVariantRequest(
        @NotBlank(message = "INVALID_BLANK")
        @Size(max = 50, message = "CONTENT_TOO_LONG")
        String sku,

        @NotBlank(message = "INVALID_BLANK")
        @Size(max = 150, message = "CONTENT_TOO_LONG")
        String variantName,

        @NotNull(message = "INVALID_NULL")
        @PositiveOrZero(message = "INVALID_NON_NEGATIVE")
        Integer weightGram,

        @NotNull(message = "INVALID_NULL")
        @PositiveOrZero(message = "INVALID_NON_NEGATIVE")
        Integer initialStock,

        @NotNull(message = "INVALID_NULL")
        @DecimalMin(value = "0.00", message = "INVALID_NON_NEGATIVE")
        @Digits(integer = 13, fraction = 2, message = "INVALID_DATA_TYPE")
        BigDecimal price,

        List<@Valid CreateProductVariantMediaRequest> media
) {
    public CreateProductVariantRequest {
        if (sku != null) sku = sku.trim();
        media = media == null ? List.of() : List.copyOf(media);
    }
}
