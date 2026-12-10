package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.UpdateInventoryRequest;
import com.danghung.ecommerce.dto.response.InventoryResponse;

public interface InventoryService {
    InventoryResponse updateStock(String productVariantId, UpdateInventoryRequest request);
}