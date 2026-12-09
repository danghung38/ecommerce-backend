package com.danghung.ecommerce.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateProductVariantRequest(
        @NotBlank(message = "INVALID_BLANK") @Size(max = 100, message = "CONTENT_TOO_LONG") String sku,
        @NotBlank(message = "INVALID_BLANK") @Size(max = 150, message = "CONTENT_TOO_LONG") String variantName,
        @NotNull(message = "INVALID_NULL") @PositiveOrZero(message = "INVALID_NON_NEGATIVE") Integer weightGram,
        @NotNull(message = "INVALID_NULL") @DecimalMin(value = "0.00", message = "INVALID_NON_NEGATIVE") @Digits(integer = 13, fraction = 2, message = "INVALID_DATA_TYPE") BigDecimal price) {
}
