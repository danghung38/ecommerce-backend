package com.danghung.ecommerce.controller;

import com.danghung.ecommerce.dto.request.CreateOrderReturnRequest;
import com.danghung.ecommerce.dto.request.OrderReturnFilterRequest;
import com.danghung.ecommerce.dto.request.UpdateOrderReturnStatusRequest;
import com.danghung.ecommerce.dto.response.ApiResponse;
import com.danghung.ecommerce.dto.response.OrderReturnResponse;
import com.danghung.ecommerce.dto.response.OrderReturnStatisticsResponse;
import com.danghung.ecommerce.dto.response.PageResponse;
import com.danghung.ecommerce.enums.ReturnStatus;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.service.itf.OrderReturnService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Order Returns")
public class OrderReturnController {
    OrderReturnService orderReturnService;

    @Operation(summary = "Export order returns as CSV")
    @GetMapping("/returns/export")
    @PreAuthorize("hasRole('ADMIN')")
    public void exportCsv(
            @RequestParam(required = false) ReturnStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            HttpServletResponse response) throws IOException {

        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Start date must be on or before end date");
        }
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"order_returns_" + LocalDate.now() + ".csv\"");

        orderReturnService.exportCsv(status, fromDate, toDate, response.getOutputStream());
    }

    @Operation(summary = "Create an order return")
    @PostMapping("/orders/{orderId}/returns")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<OrderReturnResponse> create(@PathVariable String orderId,
                                                   @RequestBody @Valid CreateOrderReturnRequest request) {
        return ApiResponse.<OrderReturnResponse>builder()
                          .code(HttpStatus.CREATED.value())
                          .message("Return request created successfully")
                          .result(orderReturnService.create(orderId, request))
                          .build();
    }

    @Operation(summary = "List order returns")
    @GetMapping("/returns")
    public ApiResponse<PageResponse<OrderReturnResponse>> getAll(
            @Valid @ParameterObject OrderReturnFilterRequest request) {
        return ApiResponse.<PageResponse<OrderReturnResponse>>builder()
                          .message("Get the list of successfully returned orders")
                          .result(orderReturnService.getAll(request))
                          .build();
    }
    @Operation(summary = "Get order return statistics")
    @GetMapping("/returns/statistics")
    public ApiResponse<OrderReturnStatisticsResponse> getStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {

        return ApiResponse.<OrderReturnStatisticsResponse>builder()
                          .message("Get successful refund statistics")
                          .result(orderReturnService.getStatistics(fromDate, toDate))
                          .build();
    }

    @Operation(summary = "Update order return status")
    @PatchMapping("/returns/{returnId}/status")
    public ApiResponse<OrderReturnResponse> updateStatus(@PathVariable String returnId,
                                                         @RequestBody @Valid UpdateOrderReturnStatusRequest request) {
        return ApiResponse.<OrderReturnResponse>builder()
                          .message("Update return status to successful")
                          .result(orderReturnService.updateStatus(returnId, request))
                          .build();
    }

    @Operation(summary = "Get an order return by ID")
    @GetMapping("/returns/{returnId}")
    public ApiResponse<OrderReturnResponse> getById(@PathVariable String returnId) {
        return ApiResponse.<OrderReturnResponse>builder()
                .result(orderReturnService.getById(returnId)).build();
    }
}
