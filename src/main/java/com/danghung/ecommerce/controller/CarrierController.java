package com.danghung.ecommerce.controller;

import com.danghung.ecommerce.dto.request.CarrierRequest;
import com.danghung.ecommerce.dto.request.UpdateStatusRequest;
import com.danghung.ecommerce.dto.response.ApiResponse;
import com.danghung.ecommerce.dto.response.CarrierResponse;
import com.danghung.ecommerce.service.itf.CarrierService;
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
@RequestMapping("/carriers")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Carriers", description = "Shipping carrier management")
public class CarrierController {
    CarrierService carrierService;

    @Operation(summary = "Create a shipping carrier",
            description = "Restores a soft-deleted carrier with the same name and enables it using the supplied fee and estimated days. Admin only.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CarrierResponse> create(@RequestBody @Valid CarrierRequest request) {
        return ApiResponse.<CarrierResponse>builder()
                .code(HttpStatus.CREATED.value())
                .message("Carrier created successfully")
                .result(carrierService.create(request))
                .build();
    }

    @Operation(summary = "Get all available shipping carriers")
    @GetMapping
    public ApiResponse<List<CarrierResponse>> getAvailable() {
        return ApiResponse.<List<CarrierResponse>>builder()
                .message("Available carriers retrieved successfully")
                .result(carrierService.getAvailable())
                .build();
    }

    @Operation(summary = "Get all shipping carriers", description = "Includes active and inactive carriers, excluding soft-deleted carriers. Admin only.")
    @GetMapping("/all")
    public ApiResponse<List<CarrierResponse>> getAll() {
        return ApiResponse.<List<CarrierResponse>>builder()
                .message("Carriers retrieved successfully")
                .result(carrierService.getAll())
                .build();
    }

    @Operation(summary = "Update a shipping carrier", description = "Updates name, base fee and estimated delivery days. Admin only.")
    @PutMapping("/{carrierId}")
    public ApiResponse<CarrierResponse> update(@PathVariable String carrierId,
                                              @RequestBody @Valid CarrierRequest request) {
        return ApiResponse.<CarrierResponse>builder()
                .message("Carrier updated successfully")
                .result(carrierService.update(carrierId, request))
                .build();
    }

    @Operation(summary = "Enable or disable a shipping carrier", description = "Sets isActive explicitly. Admin only.")
    @PatchMapping("/{carrierId}/status")
    public ApiResponse<CarrierResponse> updateStatus(@PathVariable String carrierId,
                                                    @RequestBody @Valid UpdateStatusRequest request) {
        return ApiResponse.<CarrierResponse>builder()
                .message("Carrier status updated successfully")
                .result(carrierService.updateStatus(carrierId, request))
                .build();
    }

    @Operation(summary = "Soft delete a shipping carrier", description = "Preserves the carrier record for existing orders. Admin only.")
    @DeleteMapping("/{carrierId}")
    public ApiResponse<Void> delete(@PathVariable String carrierId) {
        carrierService.delete(carrierId);
        return ApiResponse.<Void>builder()
                .message("Carrier deleted successfully")
                .build();
    }
}
