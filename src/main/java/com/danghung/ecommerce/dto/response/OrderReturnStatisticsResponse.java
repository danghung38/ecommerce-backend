package com.danghung.ecommerce.dto.response;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record OrderReturnStatisticsResponse(
        long processingCount,
        long awaitingInspectionCount,
        long completedReturnsCount,
        long rejectedReturnsCount,
        BigDecimal refundedAmount
) {}