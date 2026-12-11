package com.danghung.ecommerce.dto.response;

import lombok.Builder;

@Builder
public record InventoryResponse(String productVariantId, Integer quantityInStock) {}
