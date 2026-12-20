package com.danghung.ecommerce.controller;

import com.danghung.ecommerce.dto.request.*;
import com.danghung.ecommerce.dto.response.*;
import com.danghung.ecommerce.service.itf.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Orders", description = "Order summary and placement")
public class OrderController {
    OrderService orderService;

    @Operation(summary = "Get order statistics and delivered revenue in an optional date range")
    @GetMapping("/statistics")
    public ApiResponse<OrderStatisticsResponse> getStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ApiResponse.<OrderStatisticsResponse>builder().result(orderService.getStatistics(fromDate, toDate)).build();
    }

    @Operation(summary = "Get available shippers for admin assignment")
    @GetMapping("/shippers")
    public ApiResponse<List<ShipperResponse>> getShippers() {
        return ApiResponse.<List<ShipperResponse>>builder()
                .result(orderService.getShippers()).build();
    }

    @Operation(summary = "Assign a shipper to an order")
    @PatchMapping("/{orderId}/shipper")
    public ApiResponse<Void> assignShipper(@PathVariable String orderId,
                                          @RequestBody @Valid AssignShipperRequest request) {
        orderService.assignShipper(orderId, request);
        return ApiResponse.<Void>builder().message("Shipper assigned successfully").build();
    }

    @Operation(summary = "Get an order by ID")
    @GetMapping("/{orderId}")
    public ApiResponse<OrderResponse> getById(@PathVariable String orderId) {
        return ApiResponse.<OrderResponse>builder()
                .message("Get order by ID")
                .result(orderService.getById(orderId))
                .build();
    }

    @Operation(summary = "List orders")
    @GetMapping
    public ApiResponse<PageResponse<OrderResponse>> getAll(
            @Valid @ParameterObject OrderFilterRequest request) {
        return ApiResponse.<PageResponse<OrderResponse>>builder()
                .message("Get orders by Admin successfully")
                .result(orderService.getAll(request))
                .build();
    }

    @Operation(summary = "Get orders assigned to the current shipper")
    @GetMapping("/assigned")
    public ApiResponse<PageResponse<OrderResponse>> getAssignedOrders(
            @Valid @ParameterObject OrderFilterRequest request) {
        return ApiResponse.<PageResponse<OrderResponse>>builder()
                .message("Get assigned orders")
                .result(orderService.getAssignedOrders(request))
                .build();
    }


    @Operation(summary = "Update delivery status as the assigned shipper")
    @PatchMapping("/{orderId}/shipping-status")
    public ApiResponse<Void> updateShippingStatus(@PathVariable String orderId,
            @RequestBody @Valid UpdateOrderStatusRequest request) {
        orderService.updateShippingStatus(orderId, request);
        return ApiResponse.<Void>builder()
                .message("Update shipping status successfully")
                .build();
    }


    @Operation(summary = "Cancel my pending order")
    @PatchMapping("/{orderId}/cancel")
    public ApiResponse<Void> cancelMyOrder(@PathVariable String orderId,
            @RequestBody(required = false) @Valid CancelOrderRequest request) {
        orderService.cancelMyOrder(orderId, request);
        return ApiResponse.<Void>builder()
                .message("Cancel order successfully")
                .build();
    }



    @Operation(summary = "Update order status")
    @PatchMapping("/{orderId}/status")
    public ApiResponse<Void> updateStatus(@PathVariable String orderId,
            @RequestBody @Valid UpdateOrderStatusRequest request) {
        orderService.updateStatus(orderId, request);
        return ApiResponse.<Void>builder()
                .message("Update order status successfully")
                .build();
    }


    @Operation(summary = "Get my orders")
    @GetMapping("/me")
    public ApiResponse<PageResponse<OrderResponse>> getMyOrders(@Valid @ParameterObject OrderFilterRequest request) {
        return ApiResponse.<PageResponse<OrderResponse>>builder()
                .message("Get my orders successfully")
                .result(orderService.getMyOrders(request))
                .build();
    }



    @Operation(summary = "Calculate an order summary")
    @PostMapping("/summary")
    public ApiResponse<OrderSummaryResponse> summarize(@RequestBody @Valid OrderSummaryRequest request) {
        return ApiResponse.<OrderSummaryResponse>builder()
                .message("Order summary calculated successfully")
                .result(orderService.summarize(request))
                .build();
    }



    @Operation(summary = "Create an order")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<OrderResponse> create(@RequestBody @Valid OrderCreationRequest request) {
        return ApiResponse.<OrderResponse>builder()
                .code(HttpStatus.CREATED.value())
                .message("Order created successfully")
                .result(orderService.create(request))
                .build();
    }
}
