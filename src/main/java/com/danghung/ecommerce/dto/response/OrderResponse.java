package com.danghung.ecommerce.dto.response;

import com.danghung.ecommerce.enums.OrderStatus;
import com.danghung.ecommerce.enums.PaymentMethod;
import com.danghung.ecommerce.enums.PaymentStatus;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Builder
public record OrderResponse(String id,
                            String recipientName,
                            String recipientPhone,
                            String shippingAddress,
                            String carrierId,
                            String voucherId,
                            String voucherCode,
                            BigDecimal subtotalAmount,
                            BigDecimal discountAmount,
                            BigDecimal shippingFee,
                            BigDecimal grandTotal,
                            PaymentMethod paymentMethod,
                            PaymentStatus paymentStatus,
                            OrderStatus orderStatus,
                            LocalDateTime estimatedDeliveryAt,
                            String note,
                            List<OrderItemResponse> items) {
}
