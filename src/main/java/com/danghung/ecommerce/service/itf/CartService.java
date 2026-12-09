package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.AddToCartRequest;
import com.danghung.ecommerce.dto.request.UpdateCartItemRequest;
import com.danghung.ecommerce.dto.response.*;

public interface CartService {
    CartItemResponse addToCart(AddToCartRequest request);
    CartResponse getMyCart();
    CartItemResponse updateQuantity(String cartItemId, UpdateCartItemRequest request);
    void removeItem(String cartItemId);
}
