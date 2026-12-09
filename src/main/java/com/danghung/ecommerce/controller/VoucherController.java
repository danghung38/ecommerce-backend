package com.danghung.ecommerce.controller;

import com.danghung.ecommerce.dto.request.CreateVoucherRequest;
import com.danghung.ecommerce.dto.request.VoucherPreviewRequest;
import com.danghung.ecommerce.dto.response.ApiResponse;
import com.danghung.ecommerce.dto.response.VoucherPreviewResponse;
import com.danghung.ecommerce.dto.response.VoucherResponse;
import com.danghung.ecommerce.service.itf.VoucherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/vouchers")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Vouchers", description = "Voucher management and preview")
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

    @Operation(summary = "Preview a voucher")
    @PostMapping("/preview")
    public ApiResponse<VoucherPreviewResponse> preview(@RequestBody @Valid VoucherPreviewRequest request) {
        return ApiResponse.<VoucherPreviewResponse>builder()
                .message("Voucher preview calculated successfully")
                .result(voucherService.preview(request))
                .build();
    }
}
