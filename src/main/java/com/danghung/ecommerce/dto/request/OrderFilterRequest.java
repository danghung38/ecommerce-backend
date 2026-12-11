package com.danghung.ecommerce.dto.request;

import com.danghung.ecommerce.enums.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record OrderFilterRequest(
        @Schema(defaultValue = "1") @Min(value = 1, message = "INVALID_PAGE_NUMBER") Integer pageNo,
        @Schema(defaultValue = "10") @Min(value = 1, message = "INVALID_PAGE_SIZE")
        @Max(value = 100, message = "INVALID_PAGE_SIZE") Integer pageSize,
        OrderStatus status) {
    public OrderFilterRequest {
        pageNo = pageNo == null ? 1 : pageNo;
        pageSize = pageSize == null ? 10 : pageSize;
    }
}
