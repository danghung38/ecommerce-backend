package com.danghung.ecommerce.dto.request;

import com.danghung.ecommerce.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateOrderStatusRequest(
        @NotNull(message = "INVALID_NULL") OrderStatus status,
        @Size(max = 255, message = "CONTENT_TOO_LONG") String location,
        @Size(max = 500, message = "CONTENT_TOO_LONG") String note) {

    public UpdateOrderStatusRequest {
        location = location == null ? "" : location.trim();
        note = note == null ? "" : note.trim();
    }
}