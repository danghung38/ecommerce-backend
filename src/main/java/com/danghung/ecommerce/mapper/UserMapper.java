package com.danghung.ecommerce.mapper;

import com.danghung.ecommerce.dto.request.RegisterRequest;
import com.danghung.ecommerce.dto.request.UpdateProfileRequest;
import com.danghung.ecommerce.dto.response.UserResponse;
import com.danghung.ecommerce.entity.User;
import com.danghung.ecommerce.enums.RoleName;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.Set;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface UserMapper {

    @Mapping(target = "password", ignore = true)
    @Mapping(target = "fullName", expression = "java(request.fullName().trim())")
    User toUser(RegisterRequest request);

    @Mapping(target = "active", source = "user.active")
    UserResponse toResponse(User user, Set<RoleName> roles);

    @Mapping(target = "fullName", expression = "java(request.fullName().trim())")
    void update(UpdateProfileRequest request, @MappingTarget User user);
}
