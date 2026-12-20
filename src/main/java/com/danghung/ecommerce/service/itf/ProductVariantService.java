package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.CreateProductVariantRequest;
import com.danghung.ecommerce.dto.request.UpdateProductVariantRequest;
import com.danghung.ecommerce.dto.request.UpdateStatusRequest;
import com.danghung.ecommerce.dto.response.ProductVariantResponse;
import com.danghung.ecommerce.entity.ProductVariant;
import java.util.List;
import java.util.Map;

public interface ProductVariantService {
    ProductVariantResponse create(String productId, CreateProductVariantRequest request);

    List<ProductVariantResponse> getAll(String productId);

    Map<String, String> getThumbnailUrls(List<String> variantIds);

    List<ProductVariantResponse> getResponses(List<ProductVariant> variants);

    ProductVariantResponse update(String variantId, UpdateProductVariantRequest request);

    ProductVariantResponse updateStatus(String variantId, UpdateStatusRequest request);

    void delete(String variantId, Long version);
}
