package com.danghung.ecommerce.controller;

import com.danghung.ecommerce.dto.request.CreateVoucherRequest;
import com.danghung.ecommerce.dto.request.UpdateVoucherRequest;
import com.danghung.ecommerce.dto.request.UpdateStatusRequest;
import com.danghung.ecommerce.dto.response.ApiResponse;
import com.danghung.ecommerce.dto.response.VoucherResponse;
import com.danghung.ecommerce.service.itf.VoucherService;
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
@RequestMapping("/vouchers")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Vouchers", description = "Voucher management")
public class VoucherController {
    VoucherService voucherService;

    @Operation(summary = "Create a voucher")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<VoucherResponse> create(@RequestBody @Valid CreateVoucherRequest request) {
        return ApiResponse.<VoucherResponse>builder()
                .code(HttpStatus.CREATED.value())
                .message("Voucher created successfully")
                .result(voucherService.create(request))
                .build();
    }

    @Operation(summary = "Get currently available vouchers")
    @GetMapping
    public ApiResponse<List<VoucherResponse>> getAvailable() {
        return ApiResponse.<List<VoucherResponse>>builder()
                .message("Vouchers retrieved successfully")
                .result(voucherService.getAvailable())
                .build();
    }

    @Operation(summary = "Get all vouchers for administration",
            description = "Returns all non-deleted vouchers, including inactive, upcoming, expired and exhausted ones. Admin only.")
    @GetMapping("/all")
    public ApiResponse<List<VoucherResponse>> getAll() {
        return ApiResponse.<List<VoucherResponse>>builder()
                .message("Vouchers retrieved successfully")
                .result(voucherService.getAll())
                .build();
    }

    @Operation(summary = "Update a voucher",
            description = "Once used, only startAt, endAt and usageLimit may change. usageLimit cannot be below usedCount. Admin only.")
    @PutMapping("/{voucherId}")
    public ApiResponse<VoucherResponse> update(@PathVariable String voucherId,
                                              @RequestBody @Valid UpdateVoucherRequest request) {
        return ApiResponse.<VoucherResponse>builder()
                .message("Voucher updated successfully")
                .result(voucherService.update(voucherId, request))
                .build();
    }

    @Operation(summary = "Enable or disable a voucher", description = "Admin only.")
    @PatchMapping("/{voucherId}/status")
    public ApiResponse<VoucherResponse> updateStatus(@PathVariable String voucherId,
                                                    @RequestBody @Valid UpdateStatusRequest request) {
        return ApiResponse.<VoucherResponse>builder()
                .message("Voucher status updated successfully")
                .result(voucherService.updateStatus(voucherId, request))
                .build();
    }

    @Operation(summary = "Soft delete a voucher", description = "Sets deleted=true and isActive=false. Admin only.")
    @DeleteMapping("/{voucherId}")
    public ApiResponse<Void> delete(@PathVariable String voucherId) {
        voucherService.delete(voucherId);
        return ApiResponse.<Void>builder()
                .message("Voucher deleted successfully")
                .build();
    }
}
