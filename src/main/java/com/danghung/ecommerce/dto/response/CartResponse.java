package com.danghung.ecommerce.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
public record CartResponse(List<CartItemResponse> items,
                           long totalQuantity,
                           BigDecimal subtotalAmount,
                           boolean canCheckout) {
}
