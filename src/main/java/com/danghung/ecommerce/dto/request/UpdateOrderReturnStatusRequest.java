package com.danghung.ecommerce.dto.request;

import com.danghung.ecommerce.enums.ReturnStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateOrderReturnStatusRequest(
        @NotNull(message = "INVALID_NULL")
        ReturnStatus status,

        @Size(max = 500, message = "CONTENT_TOO_LONG")
        String rejectionReason,

        @DecimalMin(value = "0.00", message = "INVALID_POSITIVE")
        @Digits(integer = 13, fraction = 2, message = "INVALID_DATA_TYPE")
        BigDecimal refundAmount,

        @Size(max = 500, message = "CONTENT_TOO_LONG")
        String note,
        @NotNull(message = "INVALID_NULL")
        @PositiveOrZero(message = "INVALID_NON_NEGATIVE") Long version) {

    public UpdateOrderReturnStatusRequest {
        note = (note == null) ? "" : note.trim();
        rejectionReason = (rejectionReason == null) ? "" : rejectionReason.trim();
    }
}
