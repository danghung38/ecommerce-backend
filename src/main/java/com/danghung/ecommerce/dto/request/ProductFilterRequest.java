package com.danghung.ecommerce.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.math.BigDecimal;

public record ProductFilterRequest(@Schema(defaultValue = "1") @Min(value = 1, message = "INVALID_PAGE_NUMBER")
                                   Integer pageNo,
                                   @Schema(defaultValue = "10") @Min(value = 1, message = "INVALID_PAGE_SIZE") @Max(value = 100, message = "INVALID_PAGE_SIZE")
                                   Integer pageSize,
                                   @Schema(defaultValue = "createdAt:desc") String sortBy,
                                   String categoryId,
                                   String keyword,
                                   @DecimalMin(value = "0.00", message = "INVALID_NON_NEGATIVE") @Digits(integer = 13, fraction = 2, message = "INVALID_DATA_TYPE")
                                   BigDecimal minPrice,
                                   @DecimalMin(value = "0.00", message = "INVALID_NON_NEGATIVE") @Digits(integer = 13, fraction = 2, message = "INVALID_DATA_TYPE")
                                   BigDecimal maxPrice) {
    public ProductFilterRequest {
        pageNo = pageNo == null ? 1 : pageNo;
        pageSize = pageSize == null ? 10 : pageSize;
        sortBy = sortBy == null || sortBy.isBlank() ? "createdAt:desc" : sortBy.trim();
        categoryId = categoryId == null || categoryId.isBlank() ? null : categoryId.trim();
        keyword = keyword == null || keyword.isBlank() ? null : keyword.trim();
    }
}
