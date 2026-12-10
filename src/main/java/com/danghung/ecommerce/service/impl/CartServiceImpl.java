package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.request.AddToCartRequest;
import com.danghung.ecommerce.dto.request.UpdateCartItemRequest;
import com.danghung.ecommerce.dto.response.CartItemResponse;
import com.danghung.ecommerce.dto.response.CartResponse;
import com.danghung.ecommerce.entity.Cart;
import com.danghung.ecommerce.entity.CartItem;
import com.danghung.ecommerce.entity.Inventory;
import com.danghung.ecommerce.entity.Product;
import com.danghung.ecommerce.entity.ProductVariant;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.mapper.CartMapper;
import com.danghung.ecommerce.repository.CartItemRepository;
import com.danghung.ecommerce.repository.CartRepository;
import com.danghung.ecommerce.repository.InventoryRepository;
import com.danghung.ecommerce.repository.ProductVariantRepository;
import com.danghung.ecommerce.service.itf.CartService;
import com.danghung.ecommerce.utils.CurrentUserProvider;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CartServiceImpl implements CartService {
    CartRepository cartRepository;
    CartItemRepository cartItemRepository;
    InventoryRepository inventoryRepository;
    ProductVariantRepository productVariantRepository;
    CurrentUserProvider currentUserProvider;
    CartMapper cartMapper;

    @Override
    @Transactional
    public CartItemResponse addToCart(AddToCartRequest request) {
        var user = currentUserProvider.getCurrentUser();
        Cart cart = cartRepository.findByUserIdForUpdate(user.getId())
                                  .orElseGet(() -> cartRepository.saveAndFlush(Cart.builder()
                                                                                   .user(user)
                                                                                   .build()));

        ProductVariant variant = productVariantRepository.findByIdAndDeletedFalse(request.productVariantId())
                                                         .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_VARIANT_NOT_FOUND));
        Product product = variant.getProduct();

        if (!Boolean.TRUE.equals(variant.getIsActive())
                || Boolean.TRUE.equals(product.getDeleted())
                || !Boolean.TRUE.equals(product.getIsActive())) {
            throw new AppException(ErrorCode.PRODUCT_UNAVAILABLE);
        }

        Inventory inventory = inventoryRepository.findByProductVariant_Id(variant.getId())
                                                 .orElseThrow(() -> new AppException(ErrorCode.INSUFFICIENT_STOCK));
        CartItem item = cartItemRepository.findByCart_IdAndProductVariant_Id(cart.getId(), variant.getId())
                                          .orElse(null);

        long quantity = request.quantity();
        if (item != null && !Boolean.TRUE.equals(item.getDeleted())) {
            quantity += item.getQuantity();
        }
        if (quantity > inventory.getQuantityInStock()) {
            throw new AppException(ErrorCode.INSUFFICIENT_STOCK);
        }

        if (item == null) {
            item = CartItem.builder()
                           .cart(cart)
                           .productVariant(variant)
                           .build();
        }
        item.setDeleted(false);
        item.setQuantity((int) quantity);
        return cartMapper.toResponse(cartItemRepository.save(item), inventory.getQuantityInStock(), true);
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponse getMyCart() {
        Cart cart = cartRepository.findByUser_Id(currentUserProvider.getCurrentUserId()).orElse(null);
        List<CartItem> items = (cart == null)
                ? List.of()
                : cartItemRepository.findByCart_IdAndDeletedFalseOrderByCreatedAtDesc(cart.getId());

        if (items.isEmpty()) {
            return CartResponse.builder()
                               .id(cart == null ? null : cart.getId())
                               .items(List.of())
                               .totalQuantity(0L)
                               .subtotalAmount(BigDecimal.ZERO)
                               .canCheckout(false)
                               .build();
        }

        List<String> variantIds = items.stream()
                                       .map(item -> item.getProductVariant().getId())
                                       .toList();

        Map<String, Integer> stockMap = inventoryRepository.findByProductVariant_IdIn(variantIds).stream()
                                                           .collect(Collectors.toMap(
                                                                   inv -> inv.getProductVariant().getId(),
                                                                   Inventory::getQuantityInStock));

        List<CartItemResponse> responses = items.stream()
                                                .map(item -> {
                                                    int quantityInStock = stockMap.getOrDefault(item.getProductVariant().getId(), 0);
                                                    boolean available = isActive(item) && item.getQuantity() <= quantityInStock;
                                                    return cartMapper.toResponse(item, quantityInStock, available);
                                                })
                                                .toList();

        return CartResponse.builder()
                           .id(cart.getId())
                           .items(responses)
                           .totalQuantity(responses.stream().mapToLong(CartItemResponse::quantity).sum())
                           .subtotalAmount(responses.stream()
                                                    .map(CartItemResponse::lineTotal)
                                                    .reduce(BigDecimal.ZERO, BigDecimal::add))
                           .canCheckout(responses.stream().allMatch(CartItemResponse::available))
                           .build();
    }

    @Override
    @Transactional
    public CartItemResponse updateQuantity(String cartItemId, UpdateCartItemRequest request) {
        Cart cart = cartRepository.findByUserIdForUpdate(currentUserProvider.getCurrentUserId())
                                  .orElseThrow(() -> new AppException(ErrorCode.CART_NOT_FOUND));

        CartItem item = cartItemRepository.findByIdAndCart_IdAndDeletedFalse(cartItemId, cart.getId())
                                          .orElseThrow(() -> new AppException(ErrorCode.CART_ITEM_NOT_FOUND));

        if (!isActive(item)) {
            throw new AppException(ErrorCode.PRODUCT_UNAVAILABLE);
        }

        Inventory inventory = inventoryRepository.findByProductVariant_Id(item.getProductVariant().getId())
                                                 .orElseThrow(() -> new AppException(ErrorCode.INSUFFICIENT_STOCK));

        if (request.quantity() > inventory.getQuantityInStock()) {
            throw new AppException(ErrorCode.INSUFFICIENT_STOCK);
        }

        item.setQuantity(request.quantity());
        return cartMapper.toResponse(item, inventory.getQuantityInStock(), true);
    }

    @Override
    @Transactional
    public void removeItem(String cartItemId) {
        Cart cart = cartRepository.findByUserIdForUpdate(currentUserProvider.getCurrentUserId())
                .orElseThrow(() -> new AppException(ErrorCode.CART_NOT_FOUND));
        CartItem item = cartItemRepository.findByIdAndCart_IdAndDeletedFalse(cartItemId, cart.getId())
                .orElseThrow(() -> new AppException(ErrorCode.CART_ITEM_NOT_FOUND));
        item.setDeleted(true);
    }

    @Override
    @Transactional
    public void removeItems(List<CartItem> items) {
        items.forEach(item -> item.setDeleted(true));
    }

    @Override
    @Transactional
    public void removeAllItems() {
        cartRepository.findByUserIdForUpdate(currentUserProvider.getCurrentUserId())
                .ifPresent(cart -> removeItems(cartItemRepository.findByCart_IdAndDeletedFalse(cart.getId())));
    }

    private boolean isActive(CartItem item) {
        ProductVariant variant = item.getProductVariant();
        return !Boolean.TRUE.equals(variant.getDeleted())
                && Boolean.TRUE.equals(variant.getIsActive())
                && !Boolean.TRUE.equals(variant.getProduct().getDeleted())
                && Boolean.TRUE.equals(variant.getProduct().getIsActive());
    }
}
