package com.danghung.ecommerce.mapper;

import com.danghung.ecommerce.dto.request.CreateOrderReturnRequest;
import com.danghung.ecommerce.dto.response.OrderResponse;
import com.danghung.ecommerce.dto.response.OrderReturnExportResponse;
import com.danghung.ecommerce.dto.response.OrderReturnResponse;
import com.danghung.ecommerce.entity.OrderReturn;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderReturnMapper {

    @Mapping(target = "id", source = "orderReturn.id")
    @Mapping(target = "createdAt", source = "orderReturn.createdAt")
    @Mapping(target = "order", source = "orderResponse")
    OrderReturnResponse toResponse(OrderReturn orderReturn, OrderResponse orderResponse);

    @Mapping(target = "orderId", source = "order.id")
    @Mapping(target = "trackingNumber", source = "order.trackingNumber")
    @Mapping(target = "recipientName", source = "order.recipientName")
    @Mapping(target = "recipientPhone", expression = "java(\"\\t\" + orderReturn.getOrder().getRecipientPhone())")
    @Mapping(target = "rejectionReason", defaultValue = "")
    @Mapping(target = "createdAt", source = "createdAt", dateFormat = "dd/MM/yyyy HH:mm")
    OrderReturnExportResponse toExportResponse(OrderReturn orderReturn);
}
