package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.ProductRequest;
import com.danghung.ecommerce.dto.request.ProductFilterRequest;
import com.danghung.ecommerce.dto.request.UpdateStatusRequest;
import com.danghung.ecommerce.dto.response.PageResponse;
import com.danghung.ecommerce.dto.response.ProductDetailResponse;
import com.danghung.ecommerce.dto.response.ProductResponse;
import com.danghung.ecommerce.dto.response.ProductSummaryResponse;

public interface ProductService {
    ProductResponse create(ProductRequest request);

    PageResponse<ProductSummaryResponse> getAll(ProductFilterRequest request);

    PageResponse<ProductSummaryResponse> getAllForAdmin(ProductFilterRequest request);

    ProductDetailResponse getById(String productId);

    ProductResponse update(String productId, ProductRequest request);

    ProductResponse updateStatus(String productId, UpdateStatusRequest request);

    void delete(String productId, Long version);
}
