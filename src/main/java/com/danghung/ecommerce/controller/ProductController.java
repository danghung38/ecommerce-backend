package com.danghung.ecommerce.controller;

import com.danghung.ecommerce.dto.request.CreateProductRequest;
import com.danghung.ecommerce.dto.response.ApiResponse;
import com.danghung.ecommerce.dto.response.PageResponse;
import com.danghung.ecommerce.dto.response.ProductDetailResponse;
import com.danghung.ecommerce.dto.response.ProductResponse;
import com.danghung.ecommerce.dto.response.ProductSummaryResponse;
import com.danghung.ecommerce.service.itf.ProductService;
import com.danghung.ecommerce.utils.PageUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Validated
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Products", description = "Product catalog APIs")
public class ProductController {
    ProductService productService;

    @Operation(summary = "Get all active products with pagination")
    @GetMapping
    public ApiResponse<PageResponse<ProductSummaryResponse>> getAll(
            @RequestParam(defaultValue = "1") @Min(1) Integer pageNo,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer pageSize,
            @RequestParam(defaultValue = "createdAt:desc") String sortBy) {
        Pageable pageable = PageUtil.createPageable(
                pageNo, pageSize, sortBy, "id", "name", "createdAt", "updatedAt");
        return ApiResponse.<PageResponse<ProductSummaryResponse>>builder()
                .code(HttpStatus.OK.value())
                .message("Get products successfully")
                .result(productService.getAll(pageable))
                .build();
    }

    @Operation(summary = "Get product detail with all active variants and media")
    @GetMapping("/{productId}")
    public ApiResponse<ProductDetailResponse> getById(@PathVariable String productId) {
        return ApiResponse.<ProductDetailResponse>builder()
                .code(HttpStatus.OK.value())
                .message("Get product successfully")
                .result(productService.getById(productId))
                .build();
    }

    @Operation(summary = "Create a product with its thumbnail object key")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ProductResponse> create(@RequestBody @Valid CreateProductRequest request) {
        return ApiResponse.<ProductResponse>builder()
                .code(HttpStatus.CREATED.value())
                .message("Product created successfully")
                .result(productService.create(request))
                .build();
    }
}