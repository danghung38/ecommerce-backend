package com.danghung.ecommerce.controller;

import com.danghung.ecommerce.dto.request.AddToCartRequest;
import com.danghung.ecommerce.dto.request.UpdateCartItemRequest;
import com.danghung.ecommerce.dto.response.*;
import com.danghung.ecommerce.service.itf.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/carts/me")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Cart", description = "Current user cart")
public class CartController {
    CartService cartService;

    @Operation(summary = "Add a product variant to my cart")
    @PostMapping("/items")
    public ApiResponse<CartItemResponse> addToCart(@RequestBody @Valid AddToCartRequest request) {
        return ApiResponse.<CartItemResponse>builder()
                .message("Product added to cart successfully")
                .result(cartService.addToCart(request))
                .build();
    }

    @Operation(summary = "Get my cart with prices and inventory status")
    @GetMapping
    public ApiResponse<CartResponse> getMyCart() {
        return ApiResponse.<CartResponse>builder()
                .message("Cart retrieved successfully")
                .result(cartService.getMyCart())
                .build();
    }

    @Operation(summary = "Update the quantity of an item in my cart")
    @PatchMapping("/items/{cartItemId}")
    public ApiResponse<CartItemResponse> updateQuantity(@PathVariable String cartItemId,
                                                       @RequestBody @Valid UpdateCartItemRequest request) {
        return ApiResponse.<CartItemResponse>builder()
                .message("Cart item quantity updated successfully")
                .result(cartService.updateQuantity(cartItemId, request))
                .build();
    }

    @Operation(summary = "Remove all items from my cart")
    @DeleteMapping("/items")
    public ApiResponse<Void> removeAllItems() {
        cartService.removeAllItems();
        return ApiResponse.<Void>builder()
                .message("All cart items removed successfully")
                .build();
    }

    @Operation(summary = "Remove an item from my cart")
    @DeleteMapping("/items/{cartItemId}")
    public ApiResponse<Void> removeItem(@PathVariable String cartItemId) {
        cartService.removeItem(cartItemId);
        return ApiResponse.<Void>builder()
                .message("Cart item removed successfully")
                .build();
    }
}
