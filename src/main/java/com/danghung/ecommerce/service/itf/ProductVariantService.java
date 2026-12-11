package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.CreateProductVariantRequest;
import com.danghung.ecommerce.dto.request.UpdateProductVariantRequest;
import com.danghung.ecommerce.dto.request.UpdateStatusRequest;
import com.danghung.ecommerce.dto.response.ProductVariantResponse;
import com.danghung.ecommerce.entity.ProductVariant;
import java.util.List;

public interface ProductVariantService {
    ProductVariantResponse create(String productId, CreateProductVariantRequest request);

    List<ProductVariantResponse> getAll(String productId);

    List<ProductVariantResponse> getResponses(List<ProductVariant> variants);

    ProductVariantResponse update(String variantId, UpdateProductVariantRequest request);

    ProductVariantResponse updateStatus(String variantId, UpdateStatusRequest request);

    void delete(String variantId);
}
