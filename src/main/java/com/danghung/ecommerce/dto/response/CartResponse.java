package com.danghung.ecommerce.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
public record CartResponse(String id,
                           List<CartItemResponse> items,
                           long totalQuantity,
                           BigDecimal subtotalAmount,
                           boolean canCheckout) {
}
