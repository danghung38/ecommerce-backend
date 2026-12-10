package com.danghung.ecommerce.controller;

import com.danghung.ecommerce.dto.request.UpdateInventoryRequest;
import com.danghung.ecommerce.dto.response.ApiResponse;
import com.danghung.ecommerce.dto.response.InventoryResponse;
import com.danghung.ecommerce.service.itf.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/product-variants")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Inventory Management", description = "Update product variant inventory")
public class InventoryController {
    InventoryService inventoryService;

    @Operation(summary = "Update stock quantity for a product variant")
    @PatchMapping("/{productVariantId}/inventory")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<InventoryResponse> updateStock(
            @PathVariable String productVariantId,
            @RequestBody @Valid UpdateInventoryRequest request) {
        return ApiResponse.<InventoryResponse>builder()
                .code(HttpStatus.OK.value())
                .message("Inventory updated successfully")
                .result(inventoryService.updateStock(productVariantId, request))
                .build();
    }
}