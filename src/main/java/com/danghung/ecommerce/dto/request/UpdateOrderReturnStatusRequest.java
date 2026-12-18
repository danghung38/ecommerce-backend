package com.danghung.ecommerce.dto.request;

import com.danghung.ecommerce.enums.ReturnStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateOrderReturnStatusRequest(@NotNull(message = "INVALID_NULL")
                                             ReturnStatus status,

                                             @Size(max = 500, message = "CONTENT_TOO_LONG")
                                             String rejectionReason,

                                             @DecimalMin(value = "0.00", message = "INVALID_NON_NEGATIVE")
                                             @Digits(integer = 13, fraction = 2, message = "INVALID_DATA_TYPE")
                                             BigDecimal refundAmount) {

    public UpdateOrderReturnStatusRequest {
        if (rejectionReason != null) {
            rejectionReason = rejectionReason.trim();
        }
    }
}
