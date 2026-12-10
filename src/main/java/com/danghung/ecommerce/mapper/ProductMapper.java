package com.danghung.ecommerce.mapper;

import com.danghung.ecommerce.dto.request.CreateProductRequest;
import com.danghung.ecommerce.dto.response.ProductDetailResponse;
import com.danghung.ecommerce.dto.response.ProductResponse;
import com.danghung.ecommerce.dto.response.ProductSummaryResponse;
import com.danghung.ecommerce.dto.response.ProductVariantResponse;
import com.danghung.ecommerce.entity.Product;
import com.danghung.ecommerce.entity.ProductVariant;
import com.danghung.ecommerce.service.itf.AwsS3Service;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = AwsS3Service.class)
public interface ProductMapper {
    Product toEntity(CreateProductRequest request);

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "thumbnailUrl", qualifiedByName = "getFileUrl")
    ProductResponse toResponse(Product product);

    @Mapping(target = "categoryId", source = "product.category.id")
    @Mapping(target = "categoryName", source = "product.category.name")
    @Mapping(target = "thumbnailUrl", source = "product.thumbnailUrl", qualifiedByName = "getFileUrl")
    @Mapping(target = "id", source = "product.id")
    @Mapping(target = "isActive", source = "product.isActive")
    @Mapping(target = "price", source = "variant.price")
    @Mapping(target = "sku", source = "variant.sku")
    @Mapping(target = "productVariantId", source = "variant.id")
    @Mapping(target = "quantityInStock", source = "stock")
    ProductSummaryResponse toSummary(Product product, ProductVariant variant, Integer stock);

    @Mapping(target = "categoryId", source = "product.category.id")
    @Mapping(target = "categoryName", source = "product.category.name")
    @Mapping(target = "thumbnailUrl", source = "product.thumbnailUrl", qualifiedByName = "getFileUrl")
    @Mapping(target = "variants", source = "variants")
    ProductDetailResponse toDetail(Product product, List<ProductVariantResponse> variants);

}
