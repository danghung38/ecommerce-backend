package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.CreateCategoryRequest;
import com.danghung.ecommerce.dto.response.CategoryResponse;

public interface CategoryService {
    CategoryResponse create(CreateCategoryRequest request);
}
