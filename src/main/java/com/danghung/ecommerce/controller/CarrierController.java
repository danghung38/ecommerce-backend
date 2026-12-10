package com.danghung.ecommerce.controller;

import com.danghung.ecommerce.dto.request.CreateCarrierRequest;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/carriers")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Carriers", description = "Shipping carrier management")
public class CarrierController {
    CarrierService carrierService;

    @Operation(summary = "Create a shipping carrier")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CarrierResponse> create(@RequestBody @Valid CreateCarrierRequest request) {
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
}
