package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.CreateProductRequest;
import com.danghung.ecommerce.dto.response.ProductResponse;

public interface ProductService {
    ProductResponse create(CreateProductRequest request);
}
