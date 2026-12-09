package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.request.CreateInventoryRequest;
import com.danghung.ecommerce.dto.response.InventoryResponse;
import com.danghung.ecommerce.entity.ProductVariant;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.mapper.InventoryMapper;
import com.danghung.ecommerce.repository.InventoryRepository;
import com.danghung.ecommerce.repository.ProductVariantRepository;
import com.danghung.ecommerce.service.itf.InventoryService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryServiceImpl implements InventoryService {
    InventoryRepository inventoryRepository;
    ProductVariantRepository productVariantRepository;
    InventoryMapper inventoryMapper;

    @Override
    @Transactional
    public InventoryResponse create(String productVariantId, CreateInventoryRequest request) {
        if (inventoryRepository.existsByProductVariant_Id(productVariantId)) {
            throw new AppException(ErrorCode.INVENTORY_ALREADY_EXISTS);
        }
        ProductVariant productVariant = productVariantRepository.findByIdAndDeletedFalse(productVariantId)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_VARIANT_NOT_FOUND));
        return inventoryMapper.toResponse(
                inventoryRepository.save(inventoryMapper.toEntity(request, productVariant)));
    }
}
