package com.danghung.ecommerce.dto.request;

import jakarta.validation.constraints.Size;

public record CancelOrderRequest(
        @Size(max = 500, message = "CONTENT_TOO_LONG") String reason) {
    public CancelOrderRequest {
        reason = reason == null ? "" : reason.trim();
    }
}
