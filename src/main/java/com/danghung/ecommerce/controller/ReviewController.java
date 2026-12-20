package com.danghung.ecommerce.controller;

import com.danghung.ecommerce.dto.request.ReviewRequest;
import com.danghung.ecommerce.dto.response.*;
import com.danghung.ecommerce.service.itf.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Reviews", description = "Verified purchase reviews")
public class ReviewController {
    ReviewService reviewService;

    @Operation(summary = "Review an item from my delivered order")
    @PostMapping("/order-items/{orderItemId}/review")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ReviewResponse> create(@PathVariable String orderItemId, @RequestBody @Valid ReviewRequest request) {
        return ApiResponse.<ReviewResponse>builder().code(201).result(reviewService.create(orderItemId, request)).build();
    }

    @Operation(summary = "Delete a review as admin")
    @DeleteMapping("/reviews/{reviewId}")
    public ApiResponse<Void> delete(@PathVariable String reviewId) {
        reviewService.delete(reviewId);
        return ApiResponse.<Void>builder().message("Review deleted successfully").build();
    }

    @Operation(summary = "Get public reviews for a product")
    @GetMapping("/products/{productId}/reviews")
    public ApiResponse<List<ReviewResponse>> getByProduct(@PathVariable String productId) {
        return ApiResponse.<List<ReviewResponse>>builder().result(reviewService.getByProduct(productId)).build();
    }
}
