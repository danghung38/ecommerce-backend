package com.danghung.ecommerce.dto.response;

import java.math.BigDecimal;
import lombok.Builder;

@Builder
public record ProductSummaryResponse(
        String id,
        String categoryId,
        String categoryName,
        String name,
        String description,
        String thumbnailUrl,
        Boolean isActive,
        BigDecimal price,
        String sku,
        String productVariantId,
        Integer quantityInStock
) {}
