package com.danghung.ecommerce.dto.response;

import lombok.Builder;

@Builder
public record InventoryResponse(String id, String productVariantId, String sku, Integer quantityInStock) {}
