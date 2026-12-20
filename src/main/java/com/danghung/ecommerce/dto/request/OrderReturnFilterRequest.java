package com.danghung.ecommerce.dto.request;

import com.danghung.ecommerce.enums.ReturnOriginType;
import com.danghung.ecommerce.enums.ReturnStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record OrderReturnFilterRequest(
        @Min(value = 1, message = "INVALID_PAGE_NUMBER")
        Integer pageNo,

        @Min(value = 1, message = "INVALID_PAGE_SIZE")
        @Max(value = 100, message = "INVALID_PAGE_SIZE")
        Integer pageSize,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate fromDate,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate toDate,

        ReturnOriginType type,

        ReturnStatus status) {
    public OrderReturnFilterRequest {
        pageNo = pageNo == null ? 1 : pageNo;
        pageSize = pageSize == null ? 10 : pageSize;
    }
}
