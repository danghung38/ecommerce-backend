package com.danghung.ecommerce.dto.response;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record OrderItemResponse(String id,
                                String productVariantId,
                                String productId,
                                String productName,
                                String variantName,
                                int quantity,
                                BigDecimal unitPrice,
                                BigDecimal lineTotal) {
}
