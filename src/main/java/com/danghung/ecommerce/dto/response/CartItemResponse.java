package com.danghung.ecommerce.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record CartItemResponse(String id,
                               String productVariantId,
                               String productName,
                               String variantName,
                               String sku,
                               String thumbnailUrl,
                               int quantity,
                               BigDecimal unitPrice,
                               int quantityInStock,
                               boolean available) {
    @JsonProperty
    public BigDecimal lineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
