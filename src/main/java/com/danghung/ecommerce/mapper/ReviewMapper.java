package com.danghung.ecommerce.mapper;

import com.danghung.ecommerce.dto.response.ReviewResponse;
import com.danghung.ecommerce.entity.Review;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ReviewMapper {
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "fullName", source = "user.fullName")
    @Mapping(target = "productVariantId", source = "orderItem.productVariant.id")
    @Mapping(target = "variantName", source = "orderItem.variantName")
    ReviewResponse toResponse(Review review);
}
