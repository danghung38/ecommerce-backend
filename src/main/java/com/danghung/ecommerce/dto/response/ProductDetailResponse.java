package com.danghung.ecommerce.dto.response;

import java.util.List;
import lombok.Builder;

@Builder
public record ProductDetailResponse(
        String id,
        String categoryId,
        String categoryName,
        String name,
        String description,
        String thumbnailUrl,
        Boolean isActive,
        List<ProductVariantResponse> variants
) {}