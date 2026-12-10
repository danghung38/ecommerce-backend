package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.request.CreateProductVariantRequest;
import com.danghung.ecommerce.dto.response.ProductVariantResponse;
import com.danghung.ecommerce.entity.Inventory;
import com.danghung.ecommerce.entity.Product;
import com.danghung.ecommerce.entity.ProductVariant;
import com.danghung.ecommerce.entity.ProductVariantMedia;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.mapper.ProductVariantMapper;
import com.danghung.ecommerce.repository.InventoryRepository;
import com.danghung.ecommerce.repository.ProductRepository;
import com.danghung.ecommerce.repository.ProductVariantMediaRepository;
import com.danghung.ecommerce.repository.ProductVariantRepository;
import com.danghung.ecommerce.service.itf.ProductVariantService;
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
public class ProductVariantServiceImpl implements ProductVariantService {
    ProductRepository productRepository;
    ProductVariantRepository productVariantRepository;
    ProductVariantMediaRepository productVariantMediaRepository;
    InventoryRepository inventoryRepository;
    ProductVariantMapper productVariantMapper;

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProductVariantResponse create(String productId, CreateProductVariantRequest request) {
        if (productVariantRepository.existsBySku(request.sku())) {
            throw new AppException(ErrorCode.PRODUCT_SKU_EXISTED);
        }
        Product product = productRepository.findByIdAndDeletedFalse(productId)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        ProductVariant variant = productVariantMapper.toVariantEntity(request);
        variant.setProduct(product);
        ProductVariant savedVariant = productVariantRepository.save(variant);

        List<ProductVariantMedia> mediaItems = request.media().stream()
                .map(productVariantMapper::toMediaEntity)
                .toList();
        for (ProductVariantMedia media : mediaItems) {
            media.setProductVariant(savedVariant);
        }
        mediaItems = productVariantMediaRepository.saveAll(mediaItems);

        inventoryRepository.save(Inventory.builder()
                .productVariant(savedVariant)
                .quantityInStock(request.initialStock())
                .build());
        return productVariantMapper.toVariantResponse(savedVariant, mediaItems, request.initialStock());
    }
}
