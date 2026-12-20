package com.danghung.ecommerce.dto.response;

import java.time.LocalDateTime;

public record ReviewResponse(String id, String userId, String fullName,
                             String productVariantId, String variantName, Byte rating,
                             String comment, LocalDateTime createdAt, LocalDateTime updatedAt) {}
