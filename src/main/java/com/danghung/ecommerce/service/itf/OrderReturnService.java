package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.CreateOrderReturnRequest;
import com.danghung.ecommerce.dto.request.OrderReturnFilterRequest;
import com.danghung.ecommerce.dto.request.UpdateOrderReturnStatusRequest;
import com.danghung.ecommerce.dto.response.OrderReturnResponse;
import com.danghung.ecommerce.dto.response.OrderReturnStatisticsResponse;
import com.danghung.ecommerce.dto.response.PageResponse;
import com.danghung.ecommerce.enums.ReturnStatus;

import java.io.OutputStream;
import java.time.LocalDate;

public interface OrderReturnService {
    OrderReturnResponse getById(String returnId);

    OrderReturnResponse create(String orderId, CreateOrderReturnRequest request);

    PageResponse<OrderReturnResponse> getAll(OrderReturnFilterRequest request);

    OrderReturnResponse updateStatus(String returnId, UpdateOrderReturnStatusRequest request);

    OrderReturnStatisticsResponse getStatistics(LocalDate fromDate, LocalDate toDate);

    void exportCsv(ReturnStatus status, LocalDate fromDate, LocalDate toDate, OutputStream outputStream);
}
