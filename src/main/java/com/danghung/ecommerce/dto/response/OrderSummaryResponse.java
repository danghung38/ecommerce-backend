package com.danghung.ecommerce.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Builder
public record OrderSummaryResponse(List<CartItemResponse> items,
                                   String recipientName,
                                   String recipientPhone,
                                   String shippingAddress,
                                   String carrierId,
                                   String carrierName,
                                   LocalDateTime estimatedDeliveryAt,
                                   String voucherId,
                                   String voucherCode,
                                   BigDecimal subtotalAmount,
                                   BigDecimal discountAmount,
                                   BigDecimal shippingFee,
                                   BigDecimal grandTotal,
                                   boolean canCheckout) {
}
