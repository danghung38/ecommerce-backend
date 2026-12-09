package com.danghung.ecommerce.mapper;

import com.danghung.ecommerce.dto.request.CreateProductVariantRequest;
import com.danghung.ecommerce.dto.response.ProductVariantResponse;
import com.danghung.ecommerce.entity.ProductVariant;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductVariantMapper {
    ProductVariant toEntity(CreateProductVariantRequest request);

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    ProductVariantResponse toResponse(ProductVariant productVariant);
}
