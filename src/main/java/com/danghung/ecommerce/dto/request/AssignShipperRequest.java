package com.danghung.ecommerce.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AssignShipperRequest(@NotBlank(message = "INVALID_BLANK") String shipperId) {}
