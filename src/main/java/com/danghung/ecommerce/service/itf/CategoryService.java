package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.CreateCategoryRequest;
import com.danghung.ecommerce.dto.response.CategoryResponse;
import java.util.List;

public interface CategoryService {
    List<CategoryResponse> getAllActive();

    CategoryResponse create(CreateCategoryRequest request);
}
