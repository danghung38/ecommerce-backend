package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.UpdateCartItemRequest;
import com.danghung.ecommerce.dto.response.*;

public interface CartService {
    CartResponse getMyCart();
    CartItemResponse updateQuantity(String cartItemId, UpdateCartItemRequest request);
}
