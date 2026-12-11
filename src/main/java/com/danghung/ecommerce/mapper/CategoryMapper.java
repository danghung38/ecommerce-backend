package com.danghung.ecommerce.mapper;

import com.danghung.ecommerce.dto.request.CategoryRequest;
import com.danghung.ecommerce.dto.response.CategoryResponse;
import com.danghung.ecommerce.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    void update(CategoryRequest request, @MappingTarget Category category);

    @Mapping(target = "parentId", source = "parent.id")
    CategoryResponse toResponse(Category category);
}
