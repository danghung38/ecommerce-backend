package com.danghung.ecommerce.mapper;

import com.danghung.ecommerce.dto.request.CreateProductVariantMediaRequest;
import com.danghung.ecommerce.dto.request.CreateProductVariantRequest;
import com.danghung.ecommerce.dto.request.UpdateProductVariantRequest;
import com.danghung.ecommerce.dto.response.ProductVariantMediaResponse;
import com.danghung.ecommerce.dto.response.ProductVariantResponse;
import com.danghung.ecommerce.entity.ProductVariant;
import com.danghung.ecommerce.entity.ProductVariantMedia;
import com.danghung.ecommerce.service.itf.AwsS3Service;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = AwsS3Service.class)
public interface ProductVariantMapper {
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "version", ignore = true)
    ProductVariant toVariantEntity(CreateProductVariantRequest request);

    @Mapping(target = "version", ignore = true)
    void update(UpdateProductVariantRequest request, @MappingTarget ProductVariant productVariant);

    @Mapping(target = "productVariant", ignore = true)
    ProductVariantMedia toMediaEntity(CreateProductVariantMediaRequest request);

    @Mapping(target = "productId", source = "productVariant.product.id")
    @Mapping(target = "media", source = "mediaItems")
    @Mapping(target = "quantityInStock", source = "stock")
    ProductVariantResponse toVariantResponse(
            ProductVariant productVariant, List<ProductVariantMedia> mediaItems, Integer stock);

    @Mapping(target = "mediaUrl", qualifiedByName = "getFileUrl")
    ProductVariantMediaResponse toMediaResponse(ProductVariantMedia media);
}
