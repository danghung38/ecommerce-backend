package com.danghung.ecommerce.dto.request;

import com.danghung.ecommerce.enums.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OrderCreationRequest(
        @NotEmpty(message = "INVALID_EMPTY")
        @Size(max = 100, message = "TOO_MANY_CART_ITEMS")
        List<String> cartItemIds,

        @NotBlank(message = "INVALID_BLANK")
        String addressId,

        @NotBlank(message = "INVALID_BLANK")
        String carrierId,

        String voucherId,

        @NotNull(message = "INVALID_NULL")
        PaymentMethod paymentMethod,

        @Size(max = 500, message = "CONTENT_TOO_LONG")
        String note) { }
