package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.CreateProductRequest;
import com.danghung.ecommerce.dto.response.PageResponse;
import com.danghung.ecommerce.dto.response.ProductDetailResponse;
import com.danghung.ecommerce.dto.response.ProductResponse;
import com.danghung.ecommerce.dto.response.ProductSummaryResponse;
import org.springframework.data.domain.Pageable;

public interface ProductService {
    ProductResponse create(CreateProductRequest request);

    PageResponse<ProductSummaryResponse> getAll(Pageable pageable);

    ProductDetailResponse getById(String productId);
}