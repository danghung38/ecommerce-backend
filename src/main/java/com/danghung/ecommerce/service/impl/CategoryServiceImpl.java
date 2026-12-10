package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.request.CreateCategoryRequest;
import com.danghung.ecommerce.dto.response.CategoryResponse;
import com.danghung.ecommerce.entity.Category;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.mapper.CategoryMapper;
import com.danghung.ecommerce.repository.CategoryRepository;
import com.danghung.ecommerce.service.itf.CategoryService;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CategoryServiceImpl implements CategoryService {
    CategoryRepository categoryRepository;
    CategoryMapper categoryMapper;

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<CategoryResponse> getAllActive() {
        return categoryRepository.findByDeletedFalseAndIsActiveTrueOrderByNameAsc().stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public CategoryResponse create(CreateCategoryRequest request) {
        if (categoryRepository.existsByNameAndDeletedFalse(request.name())) {
            throw new AppException(ErrorCode.CATEGORY_NAME_EXISTED);
        }
        Category parent = request.parentId() == null ? null : categoryRepository.findByIdAndDeletedFalse(request.parentId())
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
        Category category = categoryMapper.toEntity(request);
        category.setParent(parent);
        return categoryMapper.toResponse(categoryRepository.save(category));
    }
}
