package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.request.OrderCreationRequest;
import com.danghung.ecommerce.dto.request.AssignShipperRequest;
import com.danghung.ecommerce.dto.request.CancelOrderRequest;
import com.danghung.ecommerce.dto.request.OrderFilterRequest;
import com.danghung.ecommerce.dto.request.OrderSummaryRequest;
import com.danghung.ecommerce.dto.request.UpdateOrderStatusRequest;
import com.danghung.ecommerce.dto.response.*;
import com.danghung.ecommerce.entity.*;
import com.danghung.ecommerce.enums.OrderStatus;
import com.danghung.ecommerce.enums.PaymentMethod;
import com.danghung.ecommerce.enums.PaymentStatus;
import com.danghung.ecommerce.enums.ReturnOriginType;
import com.danghung.ecommerce.enums.ReturnStatus;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.mapper.CartMapper;
import com.danghung.ecommerce.mapper.OrderMapper;
import com.danghung.ecommerce.repository.*;
import com.danghung.ecommerce.service.itf.CartService;
import com.danghung.ecommerce.service.itf.CarrierService;
import com.danghung.ecommerce.service.itf.ProductVariantService;
import com.danghung.ecommerce.service.itf.OrderService;
import com.danghung.ecommerce.service.itf.VoucherService;
import com.danghung.ecommerce.utils.CurrentUserProvider;
import com.danghung.ecommerce.utils.PageUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.*;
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
    CarrierService carrierService;
    OrderRepository orderRepository;
    OrderItemRepository orderItemRepository;
    TrackingLogRepository trackingLogRepository;
    VoucherRepository voucherRepository;
    CartService cartService;
    VoucherService voucherService;
    CurrentUserProvider currentUserProvider;
    OrderMapper orderMapper;
    CartMapper cartMapper;
    ProductVariantService productVariantService;
    OrderReturnRepository orderReturnRepository;
    UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public OrderStatisticsResponse getStatistics(LocalDate fromDate, LocalDate toDate) {
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Start date must be on or before end date");
        }
        return new OrderStatisticsResponse(orderRepository.countByDeletedFalse(),
                orderRepository.countByDeletedFalseAndOrderStatusIn(List.of(OrderStatus.PENDING)),
                orderRepository.countByDeletedFalseAndOrderStatusIn(List.of(OrderStatus.SHIPPING, OrderStatus.REATTEMPT)),
                orderRepository.countByDeletedFalseAndOrderStatusIn(List.of(OrderStatus.FAILED)),
                orderRepository.sumDeliveredRevenue(fromDate == null ? null : fromDate.atStartOfDay(),
                        toDate == null ? null : toDate.plusDays(1).atStartOfDay()));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<ShipperResponse> getShippers() {
        return userRepository.findAvailableShippers(null).stream()
                .map(user -> new ShipperResponse(user.getId(), user.getFullName(), user.getPhone())).toList();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void assignShipper(String orderId, AssignShipperRequest request) {
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
        if (order.getOrderStatus() != OrderStatus.CONFIRMED && order.getOrderStatus() != OrderStatus.PICKING) {
            throw new AppException(ErrorCode.ORDER_STATUS_NOT_MATCH);
        }
        User shipper = userRepository.findAvailableShippers(request.shipperId()).stream().findFirst()
                .orElseThrow(() -> new AppException(ErrorCode.SHIPPER_NOT_AVAILABLE));
        order.setShipper(shipper);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void updateStatus(String orderId, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findByIdForUpdate(orderId)
                                     .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
        OrderStatus next = request.status();

        boolean valid = switch (order.getOrderStatus()) {
            case PENDING -> next == OrderStatus.CONFIRMED || next == OrderStatus.CANCELLED;
            case CONFIRMED -> next == OrderStatus.PICKING || next == OrderStatus.CANCELLED;
            case FAILED -> next == OrderStatus.RETURNING;
            default -> false;
        };
        if (!valid) {
            throw new AppException(ErrorCode.ORDER_STATUS_NOT_MATCH);
        }

        if (next == OrderStatus.CANCELLED) {
            String reason = request.note().isEmpty() ? "Đơn hàng bị hủy bởi quản trị viên" : request.note();
            cancelOrder(order, reason);
            return;
        }

        if (next == OrderStatus.CONFIRMED
                && order.getPaymentMethod() == PaymentMethod.PAYOS
                && order.getPaymentStatus() != PaymentStatus.PAID) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "The online order has not been paid");
        }

        if (next == OrderStatus.RETURNING) {
            if (orderReturnRepository.existsByOrder_Id(orderId)) {
                throw new AppException(ErrorCode.ORDER_RETURN_EXISTED);
            }
            orderReturnRepository.save(OrderReturn.builder()
                                                  .order(order)
                                                  .originType(ReturnOriginType.FAILED_DELIVERY)
                                                  .reason(request.note())
                                                  .status(ReturnStatus.IN_TRANSIT)
                                                  .build());
        }

        order.setOrderStatus(next);
        trackingLogRepository.save(TrackingLog.builder()
                                              .order(order)
                                              .status(next)
                                              .note(request.note())
                                              .build());
    }


    @Override
    @Transactional
    @PreAuthorize("hasRole('SHIPPER')")
    public void updateShippingStatus(String orderId, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findByIdAndShipperIdForUpdate(orderId, currentUserProvider.getCurrentUserId())
                                     .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        OrderStatus next = request.status();
        boolean valid = switch (order.getOrderStatus()) {
            case PICKING, REATTEMPT -> next == OrderStatus.SHIPPING;
            case SHIPPING -> next == OrderStatus.DELIVERED || next == OrderStatus.FAILED;
            case FAILED -> next == OrderStatus.REATTEMPT;
            default -> false;
        };
        if (!valid) throw new AppException(ErrorCode.ORDER_STATUS_NOT_MATCH);

        if (next == OrderStatus.FAILED && request.note().isEmpty()) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "A delivery failure reason is required");
        }
        if (next == OrderStatus.DELIVERED && order.getPaymentMethod() == PaymentMethod.COD) {
            order.setPaymentStatus(PaymentStatus.PAID);
        }

        order.setOrderStatus(next);
        trackingLogRepository.save(TrackingLog.builder()
                                              .order(order)
                                              .status(next)
                                              .location(request.location())
                                              .note(request.note())
                                              .build());
    }

    @Override
    @Transactional
    public void cancelMyOrder(String orderId, CancelOrderRequest request) {
        Order order = orderRepository.findByIdAndUser_IdForUpdate(orderId, currentUserProvider.getCurrentUserId())
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
        if (order.getOrderStatus() != OrderStatus.PENDING) {
            throw new AppException(ErrorCode.ORDER_STATUS_NOT_MATCH);
        }

        String reason = request.reason().isEmpty() ? "Khách hàng hủy đơn" : request.reason();
        cancelOrder(order, reason);
    }


    private void cancelOrder(Order order, String reason) {
        List<OrderItem> items = orderItemRepository.findByOrderIds(List.of(order.getId()));
        List<String> variantIds = items.stream()
                                       .map(item -> item.getProductVariant().getId())
                                       .toList();

        Map<String, Inventory> inventories = inventoryRepository.findAllForUpdate(variantIds).stream()
                                                 .collect(Collectors.toMap(
                                                      inventory -> inventory.getProductVariant().getId(),
                                                      inventory -> inventory));

        for (OrderItem item : items) {
            Inventory inventory = inventories.get(item.getProductVariant().getId());
            inventory.setQuantityInStock(Math.addExact(inventory.getQuantityInStock(), item.getQuantity()));
        }

        if (order.getVoucher() != null) {
            voucherRepository.findForUsageUpdate(order.getVoucher().getId())
                             .ifPresent(voucher -> voucher.setUsedCount(Math.max(0, voucher.getUsedCount() - 1)));
        }

        order.setOrderStatus(OrderStatus.CANCELLED);
        order.setCancelReason(reason);

        if (order.getPaymentMethod() == PaymentMethod.PAYOS) {
            if (order.getPaymentStatus() == PaymentStatus.AWAITING_PAYMENT) {
                order.setPaymentStatus(PaymentStatus.FAILED);
            }
        }

        trackingLogRepository.save(TrackingLog.builder()
                                              .order(order)
                                              .status(OrderStatus.CANCELLED)
                                              .note(reason)
                                              .build());
    }

    @Override
    @Transactional
    public void cancelExpiredPayment(String orderId, LocalDateTime cutoff) {
        Order order = orderRepository.findByIdForUpdate(orderId).orElse(null);
        if (order == null
                || order.getPaymentMethod() != PaymentMethod.PAYOS
                || order.getPaymentStatus() != PaymentStatus.AWAITING_PAYMENT
                || order.getOrderStatus() != OrderStatus.PENDING
                || order.getCreatedAt().isAfter(cutoff)) {
            return;
        }

        cancelOrder(order, "Đơn hàng bị hủy do chưa thanh toán online trong vòng 15 phút");
        log.info("Cancelled unpaid order {}", orderId);
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public OrderResponse getById(String orderId) {
        Order order = orderRepository.findById(orderId).filter(found -> !found.getDeleted())
                                     .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
        var items = orderItemRepository.findByOrderIds(List.of(orderId)).stream()
                                       .map(orderMapper::toItemResponse).toList();
        return orderMapper.toResponse(order, items);
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<OrderResponse> getAll(OrderFilterRequest request) {
        Pageable pageable = PageUtil.createPageable(request.pageNo(), request.pageSize(), "createdAt:desc");
        return toOrderPage(orderRepository.findOrders(request.status(), pageable));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getMyOrders(OrderFilterRequest request) {
        String userId = currentUserProvider.getCurrentUserId();
        Pageable pageable = PageUtil.createPageable(request.pageNo(), request.pageSize(), "createdAt:desc");

        Page<Order> page = orderRepository.findMyOrders(userId, request.status(), pageable);
        return toOrderPage(page);
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('SHIPPER')")
    public PageResponse<OrderResponse> getAssignedOrders(OrderFilterRequest request) {
        Pageable pageable = PageUtil.createPageable(request.pageNo(), request.pageSize(), "createdAt:desc");
        return toOrderPage(orderRepository.findAssignedOrders(
                currentUserProvider.getCurrentUserId(), request.status(), pageable));
    }

    private PageResponse<OrderResponse> toOrderPage(Page<Order> page) {
        List<Order> orders = page.getContent();
        Map<String, List<OrderItemResponse>> itemsByOrderId = new HashMap<>();

        if (!orders.isEmpty()) {
            List<String> orderIds = orders.stream().map(Order::getId).toList();
            for (OrderItem item : orderItemRepository.findByOrderIds(orderIds)) {
                itemsByOrderId
                        .computeIfAbsent(item.getOrder().getId(), k -> new ArrayList<>())
                        .add(orderMapper.toItemResponse(item));
            }
        }

        List<OrderResponse> responses = orders.stream()
                                              .map(order -> orderMapper.toResponse(order, itemsByOrderId.getOrDefault(order.getId(), List.of())))
                                              .toList();

        return PageResponse.<OrderResponse>builder()
                           .pageNo(page.getNumber() + 1)
                           .pageSize(page.getSize())
                           .totalPage(page.getTotalPages())
                           .totalElements(page.getTotalElements())
                           .items(responses)
                           .build();
    }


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
        if (request.expectedGrandTotal() == null || order.getGrandTotal().compareTo(request.expectedGrandTotal()) != 0) {
            throw new AppException(ErrorCode.ORDER_PRICE_CHANGED);
        }
        order.setTrackingNumber("TS" + UUID.randomUUID().toString().toUpperCase(Locale.ROOT));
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
            order.getVoucher().incrementUsedCount();
        }
        List<OrderItem> savedItems = orderItemRepository.saveAll(orderItems);
        cartService.removeItems(checkout.cartItems());
        log.info("Created order {} for user {}", order.getId(), order.getUser().getId());
        return orderMapper.toResponse(
                order, savedItems.stream().map(orderMapper::toItemResponse).toList());
    }

    private Checkout checkout(OrderSummaryRequest request, boolean forUpdate) {
        String userId = currentUserProvider.getCurrentUserId();
        Cart cart = (forUpdate
                ? cartRepository.findByUserIdForUpdate(userId)
                : cartRepository.findByUser_Id(userId)).orElseThrow(() -> new AppException(ErrorCode.CART_NOT_FOUND));

        User user = cart.getUser();
        List<CartItem> cartItems = forUpdate
                ? cartItemRepository.findSelectedForCheckout(cart.getId(), request.cartItemIds())
                : cartItemRepository.findByCart_IdAndIdInAndDeletedFalseOrderById(cart.getId(), request.cartItemIds());

        if (cartItems.size() != request.cartItemIds().size()) {
            throw new AppException(ErrorCode.INVALID_CART_SELECTION);
        }

        Address address = addressRepository.findByIdAndUser_IdAndDeletedFalse(request.addressId(), user.getId())
                                           .orElseThrow(() -> new AppException(ErrorCode.ADDRESS_NOT_FOUND));

        long totalWeightGram = cartItems.stream()
                .mapToLong(item -> (long) item.getProductVariant().getWeightGram() * item.getQuantity()).sum();
        Carrier carrier = carrierService.selectCarrier(address, totalWeightGram);
        BigDecimal shippingFee = carrierService.calculateShippingFee(carrier, address, totalWeightGram);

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
        Map<String, String> thumbnails = productVariantService.getThumbnailUrls(variantIds);
        List<CartItemResponse> items = cartItems.stream()
                                                .map(item -> {
                                                    ProductVariant variant = item.getProductVariant();
                                                    Inventory inventory = inventories.get(variant.getId());
                                                    int quantityInStock =
                                                            inventory == null ? 0 : inventory.getQuantityInStock();
                                                    boolean available = variant.isAvailableFor(item.getQuantity(), quantityInStock);
                                                    return cartMapper.toResponse(item, quantityInStock, available, thumbnails.get(variant.getId()));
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
        BigDecimal total = subtotal.subtract(discount).add(shippingFee);

        if (total.compareTo(MAX_AMOUNT) > 0) {
            throw new AppException(ErrorCode.ORDER_TOTAL_EXCEEDED);
        }

        if (address.getFullAddress().length() > 500) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Shipping address must not exceed 500 characters");
        }

        Order order = Order.builder()
                           .user(user)
                           .voucher(voucher)
                           .carrier(carrier)
                           .recipientName(address.getRecipientName())
                           .recipientPhone(address.getRecipientPhone())
                           .shippingAddress(address.getFullAddress())
                           .voucherCode(voucher == null ? null : voucher.getCode())
                           .estimatedDeliveryAt(LocalDateTime.now().plusDays(carrier.getEstimatedDays()))
                           .subtotalAmount(subtotal)
                           .discountAmount(discount)
                           .shippingFee(shippingFee)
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
