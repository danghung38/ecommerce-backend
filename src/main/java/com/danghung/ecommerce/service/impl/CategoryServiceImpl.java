package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.request.CategoryRequest;
import com.danghung.ecommerce.dto.request.UpdateStatusRequest;
import com.danghung.ecommerce.dto.response.CategoryResponse;
import com.danghung.ecommerce.entity.Category;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.mapper.CategoryMapper;
import com.danghung.ecommerce.repository.CategoryRepository;
import com.danghung.ecommerce.repository.ProductRepository;
import com.danghung.ecommerce.service.itf.CategoryService;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static java.lang.Boolean.TRUE;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CategoryServiceImpl implements CategoryService {
    CategoryRepository categoryRepository;
    ProductRepository productRepository;
    CategoryMapper categoryMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllActive() {
        return categoryRepository.findAllNotDeleted(true).stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public CategoryResponse create(CategoryRequest request) {
        Category category = categoryRepository.findByNameIgnoreCase(request.name()).orElseGet(Category::new);
        if (category.getId() != null && !TRUE.equals(category.getDeleted())) {
            throw new AppException(ErrorCode.CATEGORY_NAME_EXISTED);
        }
        Category parent = resolveParent(category, request.parentId());
        categoryMapper.update(request, category);
        category.setParent(parent);
        category.setDeleted(false);
        category.setIsActive(true);
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<CategoryResponse> getAll() {
        return categoryRepository.findAllNotDeleted(false).stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public CategoryResponse update(String categoryId, CategoryRequest request) {
        Category category = getCategoryForUpdate(categoryId);
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(request.name(), categoryId)) {
            throw new AppException(ErrorCode.CATEGORY_NAME_EXISTED);
        }
        Category parent = resolveParent(category, request.parentId());
        categoryMapper.update(request, category);
        category.setParent(parent);
        return categoryMapper.toResponse(category);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public CategoryResponse updateStatus(String categoryId, UpdateStatusRequest request) {
        Category category = getCategoryForUpdate(categoryId);
        category.setIsActive(request.isActive());
        return categoryMapper.toResponse(category);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(String categoryId) {
        Category category = getCategoryForUpdate(categoryId);
        if (productRepository.existsByCategory_IdAndDeletedFalse(categoryId)) {
            throw new AppException(ErrorCode.CATEGORY_IN_USE);
        }
        if (categoryRepository.existsByParent_IdAndDeletedFalse(categoryId)) {
            throw new AppException(ErrorCode.CATEGORY_HAS_CHILDREN);
        }
        category.setDeleted(true);
        category.setIsActive(false);
    }

    private Category resolveParent(Category current, String parentId) {
        if (parentId == null) return null;

        Category parent = getCategoryForUpdate(parentId);
        if (current.getId() == null) return parent;
        Category temp = parent;
        while (temp != null) {
            if (current.getId().equals(temp.getId())) {
                throw new AppException(ErrorCode.INVALID_CATEGORY_PARENT);
            }
            temp = temp.getParent();
        }
        return parent;
    }

    private Category getCategoryForUpdate(String categoryId) {
        return categoryRepository.findByIdForUpdate(categoryId)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
    }
}
