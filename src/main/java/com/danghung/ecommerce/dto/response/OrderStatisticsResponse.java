package com.danghung.ecommerce.dto.response;

import java.math.BigDecimal;

public record OrderStatisticsResponse(long totalOrdersCount, long pendingOrdersCount,
                                      long shippingOrdersCount, long failedOrdersCount,
                                      BigDecimal revenue) {}
