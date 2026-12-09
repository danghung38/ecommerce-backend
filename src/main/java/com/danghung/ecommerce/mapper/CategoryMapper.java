package com.danghung.ecommerce.mapper;

import com.danghung.ecommerce.dto.request.CreateCategoryRequest;
import com.danghung.ecommerce.dto.response.CategoryResponse;
import com.danghung.ecommerce.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    Category toEntity(CreateCategoryRequest request);

    @Mapping(target = "parentId", source = "parent.id")
    CategoryResponse toResponse(Category category);
}
