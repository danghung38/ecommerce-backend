package com.danghung.ecommerce.controller;

import com.danghung.ecommerce.dto.request.ChangePasswordRequest;
import com.danghung.ecommerce.dto.request.RegisterRequest;
import com.danghung.ecommerce.dto.request.UpdateProfileRequest;
import com.danghung.ecommerce.dto.response.ApiResponse;
import com.danghung.ecommerce.dto.response.UserResponse;
import com.danghung.ecommerce.service.itf.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Users", description = "Registration and current user profile")
public class UserController {
    UserService userService;

    @Operation(summary = "Register a user")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.<UserResponse>builder()
                .code(HttpStatus.CREATED.value())
                .message("User registered successfully")
                .result(userService.register(request))
                .build();
    }

    @Operation(summary = "Get my profile")
    @GetMapping("/me")
    public ApiResponse<UserResponse> me() {
        return ApiResponse.<UserResponse>builder()
                .message("Get my profile successfully")
                .result(userService.me())
                .build();
    }

    @Operation(summary = "Update my profile")
    @PatchMapping("/me")
    public ApiResponse<UserResponse> update(@Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.<UserResponse>builder()
                .message("Profile updated successfully")
                .result(userService.update(request))
                .build();
    }

    @Operation(summary = "Change my password")
    @PatchMapping("/me/password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(request);
        return ApiResponse.<Void>builder()
                .message("Password changed successfully")
                .build();
    }
}
