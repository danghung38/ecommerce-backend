package com.danghung.ecommerce.dto.response;

import com.danghung.ecommerce.enums.DiscountType;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record VoucherResponse(String id,
                              String code,
                              DiscountType discountType,
                              BigDecimal discountValue,
                              BigDecimal minOrderAmount,
                              BigDecimal maxDiscountAmount,
                              Integer usageLimit,
                              int usedCount,
                              LocalDateTime startAt,
                              LocalDateTime endAt,
                              Boolean isActive) {
}
