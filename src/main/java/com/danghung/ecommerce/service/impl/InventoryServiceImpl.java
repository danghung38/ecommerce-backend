package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.request.UpdateInventoryRequest;
import com.danghung.ecommerce.dto.response.InventoryResponse;
import com.danghung.ecommerce.entity.Inventory;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.mapper.InventoryMapper;
import com.danghung.ecommerce.repository.InventoryRepository;
import com.danghung.ecommerce.service.itf.InventoryService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryServiceImpl implements InventoryService {
    InventoryRepository inventoryRepository;
    InventoryMapper inventoryMapper;

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public InventoryResponse updateStock(String productVariantId, UpdateInventoryRequest request) {
        Inventory inventory = inventoryRepository.findByProductVariantIdForUpdate(productVariantId)
                                                 .orElseThrow(() -> new AppException(ErrorCode.INVENTORY_NOT_FOUND));
        inventory.setQuantityInStock(request.quantityInStock());
        return inventoryMapper.toResponse(inventory);
    }
}
