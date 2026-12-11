package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.CategoryRequest;
import com.danghung.ecommerce.dto.request.UpdateStatusRequest;
import com.danghung.ecommerce.dto.response.CategoryResponse;
import java.util.List;

public interface CategoryService {
    List<CategoryResponse> getAllActive();

    CategoryResponse create(CategoryRequest request);

    List<CategoryResponse> getAll();

    CategoryResponse update(String categoryId, CategoryRequest request);

    CategoryResponse updateStatus(String categoryId, UpdateStatusRequest request);

    void delete(String categoryId);
}
