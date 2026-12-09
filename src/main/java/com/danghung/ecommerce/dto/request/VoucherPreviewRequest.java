package com.danghung.ecommerce.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record VoucherPreviewRequest(
        @NotBlank(message = "INVALID_BLANK")
        String voucherId,

        @NotNull(message = "INVALID_NULL")
        @DecimalMin(value = "0.00", message = "INVALID_NON_NEGATIVE")
        @Digits(integer = 13, fraction = 2, message = "INVALID_DATA_TYPE")
        BigDecimal orderAmount) {}
