package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.CreateProductVariantRequest;
import com.danghung.ecommerce.dto.response.ProductVariantResponse;

public interface ProductVariantService {
    ProductVariantResponse create(String productId, CreateProductVariantRequest request);
}
