package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.request.CreateProductRequest;
import com.danghung.ecommerce.dto.response.ProductResponse;
import com.danghung.ecommerce.entity.Category;
import com.danghung.ecommerce.entity.Product;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.mapper.ProductMapper;
import com.danghung.ecommerce.repository.CategoryRepository;
import com.danghung.ecommerce.repository.ProductRepository;
import com.danghung.ecommerce.service.itf.ProductService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductServiceImpl implements ProductService {
    CategoryRepository categoryRepository;
    ProductRepository productRepository;
    ProductMapper productMapper;

    @Override
    @Transactional
    public ProductResponse create(CreateProductRequest request) {
        Category category = categoryRepository.findByIdAndDeletedFalse(request.categoryId())
                .filter(Category::getIsActive)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
        Product product = productMapper.toEntity(request);
        product.setCategory(category);
        return productMapper.toResponse(productRepository.save(product));
    }
}
