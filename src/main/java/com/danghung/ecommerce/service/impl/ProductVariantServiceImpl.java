package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.request.CreateProductVariantRequest;
import com.danghung.ecommerce.dto.response.ProductVariantResponse;
import com.danghung.ecommerce.entity.Product;
import com.danghung.ecommerce.entity.ProductVariant;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.mapper.ProductVariantMapper;
import com.danghung.ecommerce.repository.ProductRepository;
import com.danghung.ecommerce.repository.ProductVariantRepository;
import com.danghung.ecommerce.service.itf.ProductVariantService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ProductVariantServiceImpl implements ProductVariantService {
    ProductRepository productRepository;
    ProductVariantRepository productVariantRepository;
    ProductVariantMapper productVariantMapper;

    @Override
    @Transactional
    public ProductVariantResponse create(String productId, CreateProductVariantRequest request) {
        if (productVariantRepository.existsBySku(request.sku())) {
            throw new AppException(ErrorCode.PRODUCT_SKU_EXISTED);
        }
        Product product = productRepository.findByIdAndDeletedFalse(productId)
                                           .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        ProductVariant variant = productVariantMapper.toEntity(request);
        variant.setProduct(product);
        variant = productVariantRepository.save(variant);

        return productVariantMapper.toResponse(variant);
    }
}
