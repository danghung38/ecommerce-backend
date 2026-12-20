package com.danghung.ecommerce.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.math.BigDecimal;
import java.util.List;

public record ProductFilterRequest(@Min(value = 1, message = "INVALID_PAGE_NUMBER")
                                   Integer pageNo,

                                   @Min(value = 1, message = "INVALID_PAGE_SIZE")
                                   @Max(value = 100, message = "INVALID_PAGE_SIZE")
                                   Integer pageSize,

                                   String sortBy,

                                   List<String> categoryIds,

                                   String keyword,

                                   @DecimalMin(value = "0.00", message = "INVALID_NON_NEGATIVE")
                                   @Digits(integer = 13, fraction = 2, message = "INVALID_DATA_TYPE")
                                   BigDecimal minPrice,

                                   @DecimalMin(value = "0.00", message = "INVALID_NON_NEGATIVE")
                                   @Digits(integer = 13, fraction = 2, message = "INVALID_DATA_TYPE")
                                   BigDecimal maxPrice) {

    public ProductFilterRequest {
        pageNo = pageNo == null ? 1 : pageNo;
        pageSize = pageSize == null ? 10 : pageSize;
        sortBy = sortBy == null || sortBy.isBlank() ? "createdAt:desc" : sortBy.trim();
        keyword = keyword == null || keyword.isBlank() ? null : keyword.trim();
    }
}
