package com.danghung.ecommerce.controller;

import com.danghung.ecommerce.dto.request.ProductRequest;
import com.danghung.ecommerce.dto.request.ProductFilterRequest;
import com.danghung.ecommerce.dto.request.UpdateStatusRequest;
import com.danghung.ecommerce.dto.response.ApiResponse;
import com.danghung.ecommerce.dto.response.PageResponse;
import com.danghung.ecommerce.dto.response.ProductDetailResponse;
import com.danghung.ecommerce.dto.response.ProductResponse;
import com.danghung.ecommerce.dto.response.ProductSummaryResponse;
import com.danghung.ecommerce.service.itf.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Products", description = "Product catalog APIs")
public class ProductController {
    ProductService productService;

    @Operation(summary = "List products")
    @GetMapping
    public ApiResponse<PageResponse<ProductSummaryResponse>> getAll(
            @Valid @ModelAttribute @ParameterObject ProductFilterRequest request) {
        return ApiResponse.<PageResponse<ProductSummaryResponse>>builder()
                .code(HttpStatus.OK.value())
                .message("Get products successfully")
                .result(productService.getAll(request))
                .build();
    }

    @Operation(summary = "List all products for admin")
    @GetMapping("/admin")
    public ApiResponse<PageResponse<ProductSummaryResponse>> getAllForAdmin(
            @Valid @ModelAttribute @ParameterObject ProductFilterRequest request) {
        return ApiResponse.<PageResponse<ProductSummaryResponse>>builder()
                .message("Products retrieved successfully")
                .result(productService.getAllForAdmin(request))
                .build();
    }



    @Operation(summary = "Get a product by ID")
    @GetMapping("/{productId}")
    public ApiResponse<ProductDetailResponse> getById(@PathVariable String productId) {
        return ApiResponse.<ProductDetailResponse>builder()
                .code(HttpStatus.OK.value())
                .message("Get product successfully")
                .result(productService.getById(productId))
                .build();
    }



    @Operation(summary = "Create a product")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProductResponse> create(@RequestBody @Valid ProductRequest request) {
        return ApiResponse.<ProductResponse>builder()
                .code(HttpStatus.CREATED.value())
                .message("Product created successfully")
                .result(productService.create(request))
                .build();
    }



    @Operation(summary = "Update a product")
    @PutMapping("/{productId}")
    public ApiResponse<ProductResponse> update(@PathVariable String productId,
                                              @RequestBody @Valid ProductRequest request) {
        return ApiResponse.<ProductResponse>builder()
                .message("Product updated successfully")
                .result(productService.update(productId, request))
                .build();
    }



    @Operation(summary = "Update product status")
    @PatchMapping("/{productId}/status")
    public ApiResponse<ProductResponse> updateStatus(@PathVariable String productId,
                                                    @RequestBody @Valid UpdateStatusRequest request) {
        return ApiResponse.<ProductResponse>builder()
                .message("Product status updated successfully")
                .result(productService.updateStatus(productId, request))
                .build();
    }



    @Operation(summary = "Soft delete a product")
    @DeleteMapping("/{productId}")
    public ApiResponse<Void> delete(@PathVariable String productId, @RequestParam Long version) {
        productService.delete(productId, version);
        return ApiResponse.<Void>builder()
                .message("Product deleted successfully")
                .build();
    }
}
