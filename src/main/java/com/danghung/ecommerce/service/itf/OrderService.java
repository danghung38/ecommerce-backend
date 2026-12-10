package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.*;
import com.danghung.ecommerce.dto.response.*;

public interface OrderService {
    OrderSummaryResponse summarize(OrderSummaryRequest request);
    OrderResponse create(OrderCreationRequest request);
}
