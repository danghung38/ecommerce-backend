package com.danghung.ecommerce.dto.response;

import com.danghung.ecommerce.enums.ReturnOriginType;
import com.danghung.ecommerce.enums.ReturnStatus;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record OrderReturnResponse(String id,
                                  OrderResponse order,
                                  ReturnOriginType originType,
                                  String reason,
                                  String rejectionReason,
                                  BigDecimal refundAmount,
                                  ReturnStatus status,
                                  LocalDateTime createdAt) {
}
