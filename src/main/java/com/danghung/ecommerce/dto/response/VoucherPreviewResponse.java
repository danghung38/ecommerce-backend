package com.danghung.ecommerce.dto.response;

import java.math.BigDecimal;
import lombok.Builder;

@Builder
public record VoucherPreviewResponse(
        String voucherId,
        String code,
        BigDecimal orderAmount,
        BigDecimal discountAmount,
        BigDecimal totalAfterDiscount) {}
