package com.danghung.ecommerce.mapper;

import com.danghung.ecommerce.dto.response.CartItemResponse;
import com.danghung.ecommerce.entity.CartItem;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CartMapper {
    @Mapping(target = "productVariantId", source = "item.productVariant.id")
    @Mapping(target = "productId", source = "item.productVariant.product.id")
    @Mapping(target = "productName", source = "item.productVariant.product.name")
    @Mapping(target = "variantName", source = "item.productVariant.variantName")
    @Mapping(target = "unitPrice", source = "item.productVariant.price")
    CartItemResponse toResponse(CartItem item, int quantityInStock, boolean available, String thumbnailUrl);
}
