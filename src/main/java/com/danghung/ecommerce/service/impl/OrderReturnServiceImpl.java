package com.danghung.ecommerce.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.danghung.ecommerce.dto.request.CreateOrderReturnRequest;
import com.danghung.ecommerce.dto.request.OrderReturnFilterRequest;
import com.danghung.ecommerce.dto.request.UpdateOrderReturnStatusRequest;
import com.danghung.ecommerce.dto.response.OrderReturnExportResponse;
import com.danghung.ecommerce.dto.response.OrderReturnResponse;
import com.danghung.ecommerce.dto.response.OrderReturnStatisticsResponse;
import com.danghung.ecommerce.dto.response.PageResponse;
import com.danghung.ecommerce.entity.Order;
import com.danghung.ecommerce.entity.OrderReturn;
import com.danghung.ecommerce.entity.TrackingLog;
import com.danghung.ecommerce.enums.OrderStatus;
import com.danghung.ecommerce.enums.ReturnOriginType;
import com.danghung.ecommerce.enums.ReturnStatus;
import com.danghung.ecommerce.enums.PaymentStatus;
import com.danghung.ecommerce.enums.PaymentMethod;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.mapper.OrderReturnMapper;
import com.danghung.ecommerce.repository.*;
import com.danghung.ecommerce.service.itf.OrderReturnService;
import com.danghung.ecommerce.utils.CurrentUserProvider;
import com.danghung.ecommerce.utils.PageUtil;
import jakarta.persistence.EntityManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import static com.danghung.ecommerce.utils.VersionUtil.checkVersion;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderReturnServiceImpl implements OrderReturnService {
    OrderRepository orderRepository;
    OrderReturnRepository orderReturnRepository;
    CurrentUserProvider  currentUserProvider;
    OrderReturnMapper orderReturnMapper;
    TrackingLogRepository trackingLogRepository;
    EntityManager entityManager;

    @Override
    @Transactional
    public OrderReturnResponse create(String orderId, CreateOrderReturnRequest request) {
        var userId = currentUserProvider.getCurrentUserId();
        Order order = orderRepository.findByIdAndUser_IdForUpdate(orderId, userId)
                                     .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
        if (order.getOrderStatus() != OrderStatus.DELIVERED) {
            throw new AppException(ErrorCode.ORDER_STATUS_NOT_MATCH);
        }
        order.setOrderStatus(OrderStatus.RETURNING);
        trackingLogRepository.save(TrackingLog.builder()
                                              .order(order)
                                              .status(OrderStatus.RETURNING)
                                              .note("Khách hàng yêu cầu hoàn trả đơn hàng")
                                              .build());

        OrderReturn orderReturn = OrderReturn.builder()
                                             .order(order)
                                             .originType(ReturnOriginType.CUSTOMER_REQUEST)
                                             .reason(request.reason().trim())
                                             .status(ReturnStatus.PENDING)
                                             .build();
        orderReturn = orderReturnRepository.save(orderReturn);

        return orderReturnMapper.toResponse(orderReturn);
    }


    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<OrderReturnResponse> getAll(OrderReturnFilterRequest rq) {
        if (rq.fromDate() != null && rq.toDate() != null && rq.fromDate().isAfter(rq.toDate())) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Start date must be on or before end date");
        }
        LocalDateTime from = rq.fromDate() == null ? null : rq.fromDate().atStartOfDay();
        LocalDateTime to = rq.toDate() == null ? null : rq.toDate().plusDays(1).atStartOfDay();

        Pageable pageable = PageUtil.createPageable(rq.pageNo(), rq.pageSize(), "createdAt:desc");
        Page<OrderReturn> page = orderReturnRepository.findAllOrderReturn(from, to, rq.status(), rq.type(), pageable);

        List<OrderReturnResponse> items = page.getContent().stream()
                                              .map(orderReturnMapper::toResponse)
                                              .toList();

        return PageResponse.<OrderReturnResponse>builder()
                           .pageNo(page.getNumber() + 1)
                           .pageSize(page.getSize())
                           .items(items)
                           .totalPage(page.getTotalPages())
                           .totalElements(page.getTotalElements())
                           .build();
    }


    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public void exportCsv(ReturnStatus status, LocalDate fromDate, LocalDate toDate, OutputStream outputStream){
        LocalDateTime from = fromDate == null ? null : fromDate.atStartOfDay();
        LocalDateTime to = toDate == null ? null : toDate.plusDays(1).atStartOfDay();

        int batchSize = 500;
        LocalDateTime lastCreatedAt = null;
        String lastId = null;

        try (ExcelWriter writer = EasyExcel.write(outputStream, OrderReturnExportResponse.class)
                                           .excelType(ExcelTypeEnum.CSV)
                                           .charset(StandardCharsets.UTF_8)
                                           .autoCloseStream(false)
                                           .build()) {

            WriteSheet sheet = EasyExcel.writerSheet().build();

            while (true) {
                List<OrderReturn> batch = orderReturnRepository.findBatchForExport(
                        status, from, to,
                        lastCreatedAt, lastId,
                        PageRequest.of(0, batchSize));

                List<OrderReturnExportResponse> rows = batch.stream()
                                                            .map(orderReturnMapper::toExportResponse).toList();

                writer.write(rows, sheet);
                entityManager.clear();

                if (batch.size() < batchSize) {
                    break;
                }

                OrderReturn last = batch.getLast();
                lastCreatedAt = last.getCreatedAt();
                lastId = last.getId();
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public OrderReturnStatisticsResponse getStatistics(LocalDate fromDate, LocalDate toDate) {
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new AppException(ErrorCode.INVALID_REQUEST, "Start date must be on or before end date");
        }

        LocalDateTime from = (fromDate == null) ? null : fromDate.atStartOfDay();
        LocalDateTime to = (toDate == null) ? null : toDate.plusDays(1).atStartOfDay();

        List<ReturnStatus> activeStatuses = List.of(
                ReturnStatus.PENDING,
                ReturnStatus.IN_TRANSIT,
                ReturnStatus.WAREHOUSE_RECEIVED,
                ReturnStatus.RESTOCKED
        );

        long activeReturns = orderReturnRepository.countByStatusIn(activeStatuses);
        long awaitingInspection = orderReturnRepository.countByStatusIn(List.of(ReturnStatus.WAREHOUSE_RECEIVED));
        long rejectedReturns = orderReturnRepository.countByStatusIn(List.of(ReturnStatus.REJECTED));
        long completedReturns = orderReturnRepository.countByStatusIn(List.of(ReturnStatus.REFUNDED, ReturnStatus.RETURNED));
        BigDecimal totalRefunds = orderReturnRepository.sumRefundedAmount(from, to);

        return OrderReturnStatisticsResponse.builder()
                                            .processingCount(activeReturns)
                                            .awaitingInspectionCount(awaitingInspection)
                                            .refundedAmount(totalRefunds)
                                            .completedReturnsCount(completedReturns)
                                            .rejectedReturnsCount(rejectedReturns)
                                            .build();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public OrderReturnResponse updateStatus(String returnId, UpdateOrderReturnStatusRequest request) {
        OrderReturn item = orderReturnRepository.findById(returnId)
                                                .orElseThrow(() -> new AppException(ErrorCode.ORDER_RETURN_NOT_FOUND));
        checkVersion(request.version(), item.getVersion());
        Order order = orderRepository.findByIdForUpdate(item.getOrder().getId())
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
        ReturnStatus next = request.status();

        boolean valid = switch (item.getStatus()) {
            case PENDING -> next == ReturnStatus.IN_TRANSIT || next == ReturnStatus.REJECTED;
            case IN_TRANSIT -> next == ReturnStatus.WAREHOUSE_RECEIVED;
            case WAREHOUSE_RECEIVED -> next == ReturnStatus.RESTOCKED || next == ReturnStatus.REJECTED;
            case RESTOCKED -> next == ReturnStatus.REFUNDED || next == ReturnStatus.RETURNED;
            default -> false;
        };
        if (!valid) throw new AppException(ErrorCode.ORDER_STATUS_NOT_MATCH);

        if (next == ReturnStatus.REJECTED) {
            if (request.rejectionReason().isEmpty()) {
                throw new AppException(ErrorCode.INVALID_REQUEST, "A rejection reason is required");
            }
            item.setRejectionReason(request.rejectionReason());
        }


        if (next == ReturnStatus.RETURNED) {
            if (order.getPaymentMethod() != PaymentMethod.COD || order.getPaymentStatus() == PaymentStatus.PAID) {
                throw new AppException(ErrorCode.INVALID_REQUEST, "Only unpaid COD orders can be completed without a refund");
            }
            item.setRefundAmount(BigDecimal.ZERO);
        }


        if (next == ReturnStatus.REFUNDED) {
            if (order.getPaymentStatus() != PaymentStatus.PAID) {
                throw new AppException(ErrorCode.INVALID_REQUEST, "The order has not been paid and cannot be refunded");
            }

            BigDecimal amount = request.refundAmount();
            if (amount == null || amount.compareTo(order.getGrandTotal()) > 0) {
                throw new AppException(ErrorCode.INVALID_REQUEST, "Refund amount is invalid or exceeds the order total");
            }

            item.setRefundAmount(amount);
            order.setPaymentStatus(PaymentStatus.REFUNDED);
        }

        item.setStatus(next);
        OrderStatus nextOrderStatus;
        if (next == ReturnStatus.REFUNDED || next == ReturnStatus.RETURNED) {
            nextOrderStatus = OrderStatus.RETURNED;
        } else if (next == ReturnStatus.REJECTED) {
            nextOrderStatus = OrderStatus.RETURN_REJECTED;
        } else {
            nextOrderStatus = OrderStatus.RETURNING;
        }

        order.setOrderStatus(nextOrderStatus);
        trackingLogRepository.save(TrackingLog.builder()
                                              .order(order)
                                              .status(order.getOrderStatus())
                                              .note(request.note())
                                              .build());
        orderReturnRepository.flush();
        return orderReturnMapper.toResponse(item);
    }


    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public OrderReturnResponse getById(String returnId) {
        return orderReturnMapper.toResponse(orderReturnRepository.findById(returnId)
                                                                 .orElseThrow(() -> new AppException(ErrorCode.ORDER_RETURN_NOT_FOUND)));
    }
}
