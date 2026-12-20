package com.danghung.ecommerce.controller;

import com.danghung.ecommerce.dto.request.CreateAddressRequest;
import com.danghung.ecommerce.dto.request.UpdateAddressRequest;
import com.danghung.ecommerce.dto.response.AddressResponse;
import com.danghung.ecommerce.dto.response.ApiResponse;
import com.danghung.ecommerce.service.itf.AddressService;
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
@RequestMapping("/addresses")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Addresses", description = "User address management")
public class AddressController {
    AddressService addressService;

    @Operation(summary = "Get my saved addresses")
    @GetMapping
    public ApiResponse<List<AddressResponse>> getMyAddresses() {
        return ApiResponse.<List<AddressResponse>>builder()
                .message("Addresses retrieved successfully")
                .result(addressService.getMyAddresses())
                .build();
    }

    @Operation(summary = "Create a shipping address")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AddressResponse> createAddress(@Valid @RequestBody CreateAddressRequest createAddressRequest) {
        return ApiResponse.<AddressResponse>builder()
                          .code(HttpStatus.CREATED.value())
                          .message("Address created successfully")
                          .result(addressService.createAddress(createAddressRequest))
                          .build();
    }

    @Operation(summary = "Update my shipping address")
    @PutMapping("/{addressId}")
    public ApiResponse<AddressResponse> updateAddress(@PathVariable String addressId,
                                                      @Valid @RequestBody UpdateAddressRequest request) {
        return ApiResponse.<AddressResponse>builder()
                .message("Address updated successfully")
                .result(addressService.updateAddress(addressId, request))
                .build();
    }

    @Operation(summary = "Set my default shipping address")
    @PatchMapping("/{addressId}/default")
    public ApiResponse<AddressResponse> setDefaultAddress(@PathVariable String addressId) {
        return ApiResponse.<AddressResponse>builder()
                          .message("Default address updated successfully")
                          .result(addressService.setDefaultAddress(addressId))
                          .build();
    }
}
