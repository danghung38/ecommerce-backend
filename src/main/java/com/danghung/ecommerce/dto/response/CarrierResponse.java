package com.danghung.ecommerce.dto.response;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record CarrierResponse(String id,
                              String name,
                              BigDecimal baseFee,
                              Integer estimatedDays,
                              Boolean isActive) {
}
