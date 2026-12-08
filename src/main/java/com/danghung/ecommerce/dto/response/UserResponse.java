package com.danghung.ecommerce.dto.response;
import com.danghung.ecommerce.enums.RoleName;
import java.util.Set;
public record UserResponse(String id, String email, String phone, String fullName,
                           boolean active, Set<RoleName> roles) {}
