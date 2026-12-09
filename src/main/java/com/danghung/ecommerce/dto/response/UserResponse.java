package com.danghung.ecommerce.dto.response;

import com.danghung.ecommerce.enums.RoleName;
import lombok.Builder;

import java.util.Set;

@Builder
public record UserResponse(
        String id,
        String email,
        String phone,
        String fullName,
        Boolean isActive,
        Set<RoleName> roles) {}
