package com.danghung.ecommerce.mapper;

import com.danghung.ecommerce.dto.request.CreateInventoryRequest;
import com.danghung.ecommerce.dto.response.InventoryResponse;
import com.danghung.ecommerce.entity.Inventory;
import com.danghung.ecommerce.entity.ProductVariant;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InventoryMapper {
    @Mapping(target = "productVariant", source = "productVariant")
    Inventory toEntity(CreateInventoryRequest request, ProductVariant productVariant);

    @Mapping(target = "productVariantId", source = "productVariant.id")
    @Mapping(target = "sku", source = "productVariant.sku")
    InventoryResponse toResponse(Inventory inventory);
}
