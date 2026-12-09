package com.danghung.ecommerce.controller;

import com.danghung.ecommerce.dto.request.CreateProductVariantRequest;
import com.danghung.ecommerce.dto.response.ApiResponse;
import com.danghung.ecommerce.dto.response.ProductVariantResponse;
import com.danghung.ecommerce.service.itf.ProductVariantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/products/{productId}/variants")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Product variants", description = "Product variant management")
public class ProductVariantController {
    ProductVariantService productVariantService;

    @Operation(summary = "Create a product variant")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProductVariantResponse> create(
            @PathVariable String productId,
            @RequestBody @Valid CreateProductVariantRequest request) {
        return ApiResponse.<ProductVariantResponse>builder()
                .code(HttpStatus.CREATED.value())
                .message("Product variant created successfully")
                .result(productVariantService.create(productId, request))
                .build();
    }
}
