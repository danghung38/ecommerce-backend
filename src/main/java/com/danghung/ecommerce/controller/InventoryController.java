package com.danghung.ecommerce.controller;

import com.danghung.ecommerce.dto.request.CreateInventoryRequest;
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
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/product-variants")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Inventory Management", description = "APIs for managing product variant inventory")
public class InventoryController {

    InventoryService inventoryService;

    @Operation(summary = "Create inventory for a product variant")
    @PostMapping("/{productVariantId}/inventory")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<InventoryResponse> create(
            @PathVariable String productVariantId,
            @RequestBody @Valid CreateInventoryRequest request) {

        return ApiResponse.<InventoryResponse>builder()
                          .code(HttpStatus.CREATED.value())
                          .message("Inventory created successfully")
                          .result(inventoryService.create(productVariantId, request))
                          .build();
    }
}
