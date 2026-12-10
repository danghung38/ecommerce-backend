package com.danghung.ecommerce.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;

@Builder
public record ProductVariantResponse(
        String id,
        String productId,
        String productName,
        String sku,
        String variantName,
        Integer weightGram,
        BigDecimal price,
        Boolean isActive,
        Integer quantityInStock,
        List<ProductVariantMediaResponse> media
) {}
