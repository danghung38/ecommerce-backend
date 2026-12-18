package com.danghung.ecommerce.dto.response;

import com.danghung.ecommerce.enums.OrderStatus;
import java.time.LocalDateTime;

public record TrackingLogResponse(String id,
                                  OrderStatus status,
                                  String location,
                                  String note,
                                  LocalDateTime createdAt) {
}
