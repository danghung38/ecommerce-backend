package com.danghung.ecommerce.dto.request;

import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(
        @NotNull(message = "INVALID_NULL") Boolean isActive) {}
