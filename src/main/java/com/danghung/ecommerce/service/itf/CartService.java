package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.AddToCartRequest;
import com.danghung.ecommerce.dto.request.UpdateCartItemRequest;
import com.danghung.ecommerce.dto.response.*;
import com.danghung.ecommerce.entity.CartItem;

import java.util.List;

public interface CartService {
    CartItemResponse addToCart(AddToCartRequest request);
    CartResponse getMyCart();
    CartItemResponse updateQuantity(String cartItemId, UpdateCartItemRequest request);
    void removeItem(String cartItemId);
    void removeItems(List<CartItem> items);
    void removeAllItems();
}
