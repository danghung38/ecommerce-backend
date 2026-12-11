package com.danghung.ecommerce.controller;

import com.danghung.ecommerce.dto.request.*;
import com.danghung.ecommerce.dto.response.ApiResponse;
import com.danghung.ecommerce.dto.response.IntrospectResponse;
import com.danghung.ecommerce.dto.response.TokenResponse;
import com.danghung.ecommerce.service.itf.AuthenticationService;
import com.danghung.ecommerce.service.itf.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Authentication", description = "Login, tokens and email verification")
public class AuthenticationController {
    AuthenticationService authenticationService;
    UserService userService;

    @Operation(summary = "Log in with email or phone")
    @PostMapping("/login")
    public ApiResponse<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.<TokenResponse>builder()
                .message("Logged in successfully")
                .result(authenticationService.login(request))
                .build();
    }

    @Operation(summary = "Refresh access and refresh tokens")
    @PostMapping("/refresh")
    public ApiResponse<TokenResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ApiResponse.<TokenResponse>builder()
                .message("Tokens refreshed successfully")
                .result(authenticationService.refresh(request.refreshToken()))
                .build();
    }

    @Operation(summary = "Log out and revoke tokens")
    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
                                    @Valid @RequestBody RefreshTokenRequest request) {
        authenticationService.logout(authorization.substring(7), request.refreshToken());
        return ApiResponse.<Void>builder()
                .message("Logged out successfully")
                .build();
    }

    @Operation(summary = "Check whether an access token is valid")
    @PostMapping("/introspect")
    public ApiResponse<IntrospectResponse> introspect(@Valid @RequestBody IntrospectRequest request) {
        return ApiResponse.<IntrospectResponse>builder()
                .message("Token checked successfully")
                .result(authenticationService.introspect(request.token()))
                .build();
    }

    @Operation(summary = "Verify registration email")
    @PostMapping("/verify-email")
    public ApiResponse<Void> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        userService.verifyEmail(request.email(), request.otp());
        return ApiResponse.<Void>builder()
                .message("Email verified successfully")
                .build();
    }

    @Operation(summary = "Resend registration code")
    @PostMapping("/resend-verification")
    public ApiResponse<Void> resendVerification(@Valid @RequestBody EmailRequest request) {
        userService.resendVerification(request.email());
        return ApiResponse.<Void>builder()
                .message("Verification email resent successfully")
                .build();
    }

    @Operation(summary = "Send password reset code")
    @PostMapping("/forgot-password")
    public ApiResponse<Void> forgotPassword(@Valid @RequestBody EmailRequest request) {
        userService.forgotPassword(request.email());
        return ApiResponse.<Void>builder()
                .message("If the email exists, a reset code has been sent")
                .build();
    }

    @Operation(summary = "Reset password with email code")
    @PostMapping("/reset-password")
    public ApiResponse<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        userService.resetPassword(request);
        return ApiResponse.<Void>builder()
                .message("Password reset successfully")
                .build();
    }
}
