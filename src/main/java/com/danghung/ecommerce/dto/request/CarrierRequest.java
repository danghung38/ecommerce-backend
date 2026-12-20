package com.danghung.ecommerce.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CarrierRequest(
        @NotBlank(message = "INVALID_BLANK")
        @Size(max = 150, message = "CONTENT_TOO_LONG")
        String name,
        @NotNull(message = "INVALID_NULL")
        @DecimalMin(value = "0.00", message = "INVALID_NON_NEGATIVE")
        @Digits(integer = 13, fraction = 2, message = "INVALID_REQUEST")
        BigDecimal baseFee,
        @NotNull(message = "INVALID_NULL")
        @DecimalMin(value = "0.00", message = "INVALID_NON_NEGATIVE")
        @Digits(integer = 13, fraction = 2, message = "INVALID_REQUEST")
        BigDecimal extraKgFee,
        @NotNull(message = "INVALID_NULL")
        @DecimalMin(value = "0.00", message = "INVALID_NON_NEGATIVE")
        @Digits(integer = 13, fraction = 2, message = "INVALID_REQUEST")
        BigDecimal interProvinceFee,
        @NotNull(message = "INVALID_NULL")
        @Positive(message = "INVALID_POSITIVE")
        Integer estimatedDays,
        @Schema(description = "Required when updating a versioned record; use the version returned by its latest response")
        @PositiveOrZero(message = "INVALID_NON_NEGATIVE") Long version) {
    public CarrierRequest {
        if (name != null) name = name.trim();
    }
}
