package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.request.OrderCreationRequest;
import com.danghung.ecommerce.dto.request.OrderSummaryRequest;
import com.danghung.ecommerce.dto.response.CartItemResponse;
import com.danghung.ecommerce.dto.response.OrderResponse;
import com.danghung.ecommerce.dto.response.OrderSummaryResponse;
import com.danghung.ecommerce.entity.*;
import com.danghung.ecommerce.enums.OrderStatus;
import com.danghung.ecommerce.enums.PaymentMethod;
import com.danghung.ecommerce.enums.PaymentStatus;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.mapper.CartMapper;
import com.danghung.ecommerce.mapper.OrderMapper;
import com.danghung.ecommerce.repository.*;
import com.danghung.ecommerce.service.itf.CartService;
import com.danghung.ecommerce.service.itf.OrderService;
import com.danghung.ecommerce.service.itf.VoucherService;
import com.danghung.ecommerce.utils.CurrentUserProvider;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class OrderServiceImpl implements OrderService {
    static final BigDecimal MAX_AMOUNT = new BigDecimal("9999999999999.99");
    CartRepository cartRepository;
    CartItemRepository cartItemRepository;
    InventoryRepository inventoryRepository;
    AddressRepository addressRepository;
    CarrierRepository carrierRepository;
    OrderRepository orderRepository;
    OrderItemRepository orderItemRepository;
    TrackingLogRepository trackingLogRepository;
    CartService cartService;
    VoucherService voucherService;
    CurrentUserProvider currentUserProvider;
    OrderMapper orderMapper;
    CartMapper cartMapper;

    @Override
    @Transactional(readOnly = true)
    public OrderSummaryResponse summarize(OrderSummaryRequest request) {
        Checkout checkout = checkout(request, false);
        return orderMapper.toSummaryResponse(
                checkout.order(),
                checkout.items(),
                checkout.items().stream().allMatch(CartItemResponse::available));
    }

    @Override
    @Transactional
    public OrderResponse create(OrderCreationRequest request) {
        Checkout checkout = checkout(orderMapper.toSummaryRequest(request), true);

        if (checkout.items().stream().anyMatch(item -> !item.available())) {
            throw new AppException(ErrorCode.INSUFFICIENT_STOCK);
        }

        Order order = checkout.order();
        order.setPaymentMethod(request.paymentMethod());
        order.setPaymentStatus(
                request.paymentMethod() == PaymentMethod.COD
                        ? PaymentStatus.UNPAID
                        : PaymentStatus.AWAITING_PAYMENT);
        order.setOrderStatus(OrderStatus.PENDING);
        order.setNote(request.note());
        order = orderRepository.save(order);
        trackingLogRepository.save(TrackingLog.builder()
                .order(order)
                .status(order.getOrderStatus())
                .note("Order placed")
                .build());
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem item : checkout.cartItems()) {
            Inventory inventory = checkout.inventories().get(item.getProductVariant().getId());
            inventory.setQuantityInStock(inventory.getQuantityInStock() - item.getQuantity());
            orderItems.add(orderMapper.toOrderItem(item, order));
        }
        if (order.getVoucher() != null) {
            order.getVoucher().setUsedCount(order.getVoucher().getUsedCount() + 1);
        }
        List<OrderItem> savedItems = orderItemRepository.saveAll(orderItems);
        cartService.removeItems(checkout.cartItems());
        log.info("Created order {} for user {}", order.getId(), order.getUser().getId());
        return orderMapper.toResponse(
                order, savedItems.stream().map(orderMapper::toItemResponse).toList());
    }

    private Checkout checkout(OrderSummaryRequest request, boolean forUpdate) {
        String userId = currentUserProvider.getCurrentUserId();
        if (new HashSet<>(request.cartItemIds()).size() != request.cartItemIds().size()) {
            throw new AppException(ErrorCode.INVALID_CART_SELECTION);
        }

        Cart cart = (forUpdate
                        ? cartRepository.findByUserIdForUpdate(userId)
                        : cartRepository.findByUser_Id(userId)).orElseThrow(() -> new AppException(ErrorCode.CART_NOT_FOUND));

        User user = currentUserProvider.getCurrentUser();
        List<CartItem> cartItems = cartItemRepository
                .findByCart_IdAndIdInAndDeletedFalseOrderById(cart.getId(), request.cartItemIds());

        if (cartItems.isEmpty() || cartItems.size() != request.cartItemIds().size()) {
            throw new AppException(ErrorCode.INVALID_CART_SELECTION);
        }

        Address address = addressRepository.findByIdAndUser_IdAndDeletedFalse(request.addressId(), user.getId())
                                           .orElseThrow(() -> new AppException(ErrorCode.ADDRESS_NOT_FOUND));

        Carrier carrier = carrierRepository.findByIdAndDeletedFalseAndIsActiveTrue(request.carrierId())
                        .orElseThrow(() -> new AppException(ErrorCode.CARRIER_NOT_AVAILABLE));

        List<String> variantIds = cartItems.stream()
                                           .map(item -> item.getProductVariant().getId())
                                           .toList();
        List<Inventory> stock = forUpdate
                        ? inventoryRepository.findAllForUpdate(variantIds)
                        : inventoryRepository.findByProductVariant_IdIn(variantIds);
        Map<String, Inventory> inventories = stock.stream()
                            .collect(Collectors.toMap(
                                     inventory -> inventory.getProductVariant().getId(),
                                     inventory -> inventory));
        List<CartItemResponse> items = cartItems.stream()
                         .map(item -> {
                             ProductVariant variant = item.getProductVariant();
                             Inventory inventory = inventories.get(variant.getId());
                             int quantityInStock =
                                     inventory == null ? 0 : inventory.getQuantityInStock();
                             boolean available =
                                     !variant.getDeleted()
                                             && variant.getIsActive()
                                             && !variant.getProduct().getDeleted()
                                             && variant.getProduct().getIsActive()
                                             && item.getQuantity() <= quantityInStock;
                             return cartMapper.toResponse(item, quantityInStock, available);
                         }).toList();

        BigDecimal subtotal = items.stream()
                     .map(CartItemResponse::lineTotal)
                     .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (subtotal.compareTo(MAX_AMOUNT) > 0) {
            throw new AppException(ErrorCode.ORDER_TOTAL_EXCEEDED);
        }

        VoucherService.Calculation voucherCalculation = voucherService.calculate(request.voucherId(), subtotal, forUpdate);
        Voucher voucher = voucherCalculation.voucher();

        BigDecimal discount = voucherCalculation.discountAmount();
        BigDecimal total = subtotal.subtract(discount).add(carrier.getBaseFee());

        if (total.compareTo(MAX_AMOUNT) > 0) {
            throw new AppException(ErrorCode.ORDER_TOTAL_EXCEEDED);
        }

        String shippingAddress = String.join(", ", address.getAddressLine(), address.getWard(), address.getProvince());
        if (shippingAddress.length() > 500) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Shipping address must not exceed 500 characters");
        }

        Order order = Order.builder()
                     .user(user)
                     .voucher(voucher)
                     .carrier(carrier)
                     .recipientName(address.getRecipientName())
                     .recipientPhone(address.getRecipientPhone())
                     .shippingAddress(shippingAddress)
                     .voucherCode(voucher == null ? null : voucher.getCode())
                     .estimatedDeliveryAt(LocalDateTime.now().plusDays(carrier.getEstimatedDays()))
                     .subtotalAmount(subtotal)
                     .discountAmount(discount)
                     .shippingFee(carrier.getBaseFee())
                     .grandTotal(total)
                     .build();

        return new Checkout(order, cartItems, inventories, items);
    }

    private record Checkout(
            Order order,
            List<CartItem> cartItems,
            Map<String, Inventory> inventories,
            List<CartItemResponse> items) {
    }
}
