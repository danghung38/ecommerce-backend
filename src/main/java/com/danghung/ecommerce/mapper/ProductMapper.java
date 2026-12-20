package com.danghung.ecommerce.mapper;

import com.danghung.ecommerce.dto.request.ProductRequest;
import com.danghung.ecommerce.dto.response.ProductDetailResponse;
import com.danghung.ecommerce.dto.response.ProductResponse;
import com.danghung.ecommerce.dto.response.ProductSummaryResponse;
import com.danghung.ecommerce.dto.response.ProductVariantResponse;
import com.danghung.ecommerce.entity.Product;
import com.danghung.ecommerce.service.itf.AwsS3Service;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = AwsS3Service.class)
public interface ProductMapper {
    @Mapping(target = "version", ignore = true)
    Product toEntity(ProductRequest request);

    @Mapping(target = "version", ignore = true)
    void update(ProductRequest request, @MappingTarget Product product);

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "thumbnailUrl", qualifiedByName = "getFileUrl")
    ProductResponse toResponse(Product product);

    @Mapping(target = "thumbnailUrl", qualifiedByName = "getFileUrl")
    ProductSummaryResponse toSummary(ProductSummaryResponse product);

    @Mapping(target = "categoryId", source = "product.category.id")
    @Mapping(target = "categoryName", source = "product.category.name")
    @Mapping(target = "thumbnailUrl", source = "product.thumbnailUrl", qualifiedByName = "getFileUrl")
    @Mapping(target = "variants", source = "variants")
    ProductDetailResponse toDetail(Product product, List<ProductVariantResponse> variants);

}
