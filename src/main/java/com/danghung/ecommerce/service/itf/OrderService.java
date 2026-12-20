package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.*;
import com.danghung.ecommerce.dto.response.OrderResponse;
import com.danghung.ecommerce.dto.response.OrderSummaryResponse;
import com.danghung.ecommerce.dto.response.PageResponse;

import java.time.LocalDateTime;
import java.util.List;
import com.danghung.ecommerce.dto.response.ShipperResponse;

public interface OrderService {
    com.danghung.ecommerce.dto.response.OrderStatisticsResponse getStatistics(java.time.LocalDate fromDate, java.time.LocalDate toDate);

    List<ShipperResponse> getShippers();

    void assignShipper(String orderId, AssignShipperRequest request);

    OrderResponse getById(String orderId);

    PageResponse<OrderResponse> getAll(OrderFilterRequest request);

    PageResponse<OrderResponse> getAssignedOrders(OrderFilterRequest request);

    void cancelMyOrder(String orderId, CancelOrderRequest request);

    void updateStatus(String orderId, UpdateOrderStatusRequest request);

    void updateShippingStatus(String orderId, UpdateOrderStatusRequest request);

    void cancelExpiredPayment(String orderId, LocalDateTime cutoff);

    OrderSummaryResponse summarize(OrderSummaryRequest request);

    OrderResponse create(OrderCreationRequest request);

    PageResponse<OrderResponse> getMyOrders(OrderFilterRequest request);
}
