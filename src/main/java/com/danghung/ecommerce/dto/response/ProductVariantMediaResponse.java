package com.danghung.ecommerce.dto.response;

import com.danghung.ecommerce.enums.MediaType;
import lombok.Builder;

@Builder
public record ProductVariantMediaResponse(
        String id,
        String mediaUrl,
        MediaType mediaType,
        Integer sortOrder
) {}