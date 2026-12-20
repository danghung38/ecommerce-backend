package com.danghung.ecommerce.controller;

import com.danghung.ecommerce.dto.request.CreateProductVariantRequest;
import com.danghung.ecommerce.dto.request.UpdateProductVariantRequest;
import com.danghung.ecommerce.dto.request.UpdateStatusRequest;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Product variants", description = "Product variant management")
public class ProductVariantController {
    ProductVariantService productVariantService;


    @Operation(summary = "Create a product variant")
    @PostMapping("/admin/products/{productId}/variants")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProductVariantResponse> create(@PathVariable String productId,
                                                      @RequestBody @Valid CreateProductVariantRequest request) {
        return ApiResponse.<ProductVariantResponse>builder()
                          .code(HttpStatus.CREATED.value())
                          .message("Product variant created successfully")
                          .result(productVariantService.create(productId, request))
                          .build();
    }



    @Operation(summary = "List product variants")
    @GetMapping("/admin/products/{productId}/variants")
    public ApiResponse<List<ProductVariantResponse>> getAll(@PathVariable String productId) {
        return ApiResponse.<List<ProductVariantResponse>>builder()
                          .message("Product variants retrieved successfully")
                          .result(productVariantService.getAll(productId))
                          .build();
    }



    @Operation(summary = "Update a product variant")
    @PutMapping("/admin/variants/{variantId}")
    public ApiResponse<ProductVariantResponse> update(@PathVariable String variantId,
                                                      @RequestBody @Valid UpdateProductVariantRequest request) {
        return ApiResponse.<ProductVariantResponse>builder()
                          .message("Product variant updated successfully")
                          .result(productVariantService.update(variantId, request))
                          .build();
    }




    @Operation(summary = "Update product variant status")
    @PatchMapping("/admin/variants/{variantId}/status")
    public ApiResponse<ProductVariantResponse> updateStatus(@PathVariable String variantId,
                                                            @RequestBody @Valid UpdateStatusRequest request) {
        return ApiResponse.<ProductVariantResponse>builder()
                          .message("Product variant status updated successfully")
                          .result(productVariantService.updateStatus(variantId, request))
                          .build();
    }




    @Operation(summary = "Soft delete a product variant")
    @DeleteMapping("/admin/variants/{variantId}")
    public ApiResponse<Void> delete(@PathVariable String variantId, @RequestParam Long version) {
        productVariantService.delete(variantId, version);
        return ApiResponse.<Void>builder().message("Product variant deleted successfully").build();
    }
}
