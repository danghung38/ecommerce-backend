package com.danghung.ecommerce.dto.request;

import com.danghung.ecommerce.enums.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;

public record OrderCreationRequest(
        @NotEmpty(message = "INVALID_EMPTY")
        @Size(max = 100, message = "TOO_MANY_CART_ITEMS")
        List<String> cartItemIds,

        @NotBlank(message = "INVALID_BLANK")
        String addressId,

        String voucherId,

        @NotNull(message = "INVALID_NULL")
        PaymentMethod paymentMethod,

        @Size(max = 500, message = "CONTENT_TOO_LONG")
        String note,

        @NotNull(message = "INVALID_NULL")
        @DecimalMin(value = "0.00", message = "INVALID_NON_NEGATIVE")
        @Digits(integer = 13, fraction = 2, message = "INVALID_DATA_TYPE")
        BigDecimal expectedGrandTotal) { }
