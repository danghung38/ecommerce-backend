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

    @Operation(summary = "Create a carrier")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CarrierResponse> create(@RequestBody @Valid CarrierRequest request) {
        return ApiResponse.<CarrierResponse>builder()
                .code(HttpStatus.CREATED.value())
                .message("Carrier created successfully")
                .result(carrierService.create(request))
                .build();
    }


    @Operation(summary = "List carriers")
    @GetMapping("/all")
    public ApiResponse<List<CarrierResponse>> getAll() {
        return ApiResponse.<List<CarrierResponse>>builder()
                .message("Carriers retrieved successfully")
                .result(carrierService.getAll())
                .build();
    }

    @Operation(summary = "Update a carrier")
    @PutMapping("/{carrierId}")
    public ApiResponse<CarrierResponse> update(@PathVariable String carrierId,
                                              @RequestBody @Valid CarrierRequest request) {
        return ApiResponse.<CarrierResponse>builder()
                .message("Carrier updated successfully")
                .result(carrierService.update(carrierId, request))
                .build();
    }

    @Operation(summary = "Update carrier status")
    @PatchMapping("/{carrierId}/status")
    public ApiResponse<CarrierResponse> updateStatus(@PathVariable String carrierId,
                                                    @RequestBody @Valid UpdateStatusRequest request) {
        return ApiResponse.<CarrierResponse>builder()
                .message("Carrier status updated successfully")
                .result(carrierService.updateStatus(carrierId, request))
                .build();
    }

    @Operation(summary = "Soft delete a carrier")
    @DeleteMapping("/{carrierId}")
    public ApiResponse<Void> delete(@PathVariable String carrierId, @RequestParam Long version) {
        carrierService.delete(carrierId, version);
        return ApiResponse.<Void>builder()
                .message("Carrier deleted successfully")
                .build();
    }
}
