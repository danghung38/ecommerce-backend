package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.CreateInventoryRequest;
import com.danghung.ecommerce.dto.response.InventoryResponse;

public interface InventoryService {
    InventoryResponse create(String productVariantId, CreateInventoryRequest request);
}
