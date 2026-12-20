package com.danghung.ecommerce.dto.response;

import lombok.Builder;

@Builder
public record ProductResponse(
        String id, String categoryId, String categoryName, String name, String description,
        String thumbnailUrl, Boolean isActive, Long version) {}
