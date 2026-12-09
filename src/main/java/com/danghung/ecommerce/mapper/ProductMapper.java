package com.danghung.ecommerce.mapper;

import com.danghung.ecommerce.dto.request.CreateProductRequest;
import com.danghung.ecommerce.dto.response.ProductResponse;
import com.danghung.ecommerce.entity.Product;
import com.danghung.ecommerce.service.itf.AwsS3Service;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = AwsS3Service.class)
public interface ProductMapper {
    Product toEntity(CreateProductRequest request);

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "thumbnailUrl", qualifiedByName = "getFileUrl")
    ProductResponse toResponse(Product product);
}
