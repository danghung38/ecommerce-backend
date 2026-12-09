package com.danghung.ecommerce.mapper;

import com.danghung.ecommerce.dto.response.CartItemResponse;
import com.danghung.ecommerce.entity.CartItem;
import com.danghung.ecommerce.service.itf.AwsS3Service;
import org.mapstruct.*;

@Mapper(componentModel = "spring", uses = AwsS3Service.class)
public interface CartMapper {
    @Mapping(target = "productVariantId", source = "item.productVariant.id")
    @Mapping(target = "productName", source = "item.productVariant.product.name")
    @Mapping(target = "variantName", source = "item.productVariant.variantName")
    @Mapping(target = "sku", source = "item.productVariant.sku")
    @Mapping(target = "thumbnailUrl", source = "item.productVariant.product.thumbnailUrl", qualifiedByName = "getFileUrl")
    @Mapping(target = "unitPrice", source = "item.productVariant.price")
    CartItemResponse toResponse(CartItem item, int quantityInStock, boolean available);
}
