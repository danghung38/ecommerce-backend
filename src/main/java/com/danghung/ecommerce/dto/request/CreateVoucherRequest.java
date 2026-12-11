package com.danghung.ecommerce.dto.request;

import com.danghung.ecommerce.enums.DiscountType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;

public record CreateVoucherRequest(
        @NotBlank(message = "INVALID_BLANK") @Size(max = 50, message = "CONTENT_TOO_LONG")
        String code,

        @NotNull(message = "INVALID_NULL")
        DiscountType discountType,

        @NotNull(message = "INVALID_NULL")
        @DecimalMin(value = "0.01", message = "INVALID_POSITIVE")
        @Digits(integer = 13, fraction = 2, message = "INVALID_DATA_TYPE")
        BigDecimal discountValue,

        @DecimalMin(value = "0.00", message = "INVALID_NON_NEGATIVE")
        @Digits(integer = 13, fraction = 2, message = "INVALID_DATA_TYPE")
        BigDecimal minOrderAmount,

        @DecimalMin(value = "0.01", message = "INVALID_POSITIVE")
        @Digits(integer = 13, fraction = 2, message = "INVALID_DATA_TYPE")
        BigDecimal maxDiscountAmount,

        @Positive(message = "INVALID_POSITIVE") Integer usageLimit,
        @NotNull(message = "INVALID_NULL") LocalDateTime startAt,
        @NotNull(message = "INVALID_NULL") LocalDateTime endAt,
        @NotNull(message = "INVALID_NULL") Boolean isActive) {

        public CreateVoucherRequest {
                if (code != null) code = code.trim().toUpperCase(Locale.ROOT);
                if (minOrderAmount == null) minOrderAmount = BigDecimal.ZERO;
        }
}
