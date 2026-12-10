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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Orders", description = "Order summary and placement")
public class OrderController {
    OrderService orderService;

    @Operation(summary = "Calculate an order summary",
            description = "Returns current prices, discount, shipping fee and stock availability without reserving stock.")
    @PostMapping("/summary")
    public ApiResponse<OrderSummaryResponse> summarize(@RequestBody @Valid OrderSummaryRequest request) {
        return ApiResponse.<OrderSummaryResponse>builder()
                .message("Order summary calculated successfully")
                .result(orderService.summarize(request))
                .build();
    }

    @Operation(summary = "Place an order",
            description = "Recalculates totals and locks inventory before deducting stock. PAYOS records an awaiting-payment order; no payment link is created yet.")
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
