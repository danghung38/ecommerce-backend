package com.danghung.ecommerce.dto.response;

import lombok.Builder;

@Builder
public record CategoryResponse(String id, String parentId, String name, String description, Boolean isActive) {}
