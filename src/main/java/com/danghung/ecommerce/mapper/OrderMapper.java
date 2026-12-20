package com.danghung.ecommerce.mapper;

import com.danghung.ecommerce.dto.request.OrderCreationRequest;
import com.danghung.ecommerce.dto.request.OrderSummaryRequest;
import com.danghung.ecommerce.dto.response.CartItemResponse;
import com.danghung.ecommerce.dto.response.OrderItemResponse;
import com.danghung.ecommerce.dto.response.OrderResponse;
import com.danghung.ecommerce.dto.response.OrderSummaryResponse;
import com.danghung.ecommerce.entity.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    OrderSummaryRequest toSummaryRequest(OrderCreationRequest request);

    @Mapping(target = "productVariantId", source = "productVariant.id")
    @Mapping(target = "productId", source = "productVariant.product.id")
    @Mapping(target = "lineTotal", expression = "java(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))")
    OrderItemResponse toItemResponse(OrderItem item);

    @Mapping(target = "carrierId", source = "order.carrier.id")
    @Mapping(target = "carrierName", source = "order.carrier.name")
    @Mapping(target = "voucherId", source = "order.voucher.id")
    @Mapping(target = "shipperId", source = "order.shipper.id")
    @Mapping(target = "shipperName", source = "order.shipper.fullName")
    OrderResponse toResponse(Order order, List<OrderItemResponse> items);

    @Mapping(target = "carrierId", source = "order.carrier.id")
    @Mapping(target = "carrierName", source = "order.carrier.name")
    @Mapping(target = "voucherId", source = "order.voucher.id")
    OrderSummaryResponse toSummaryResponse(Order order, List<CartItemResponse> items, boolean canCheckout);

    @Mapping(target = "productName", source = "item.productVariant.product.name")
    @Mapping(target = "variantName", source = "item.productVariant.variantName")
    @Mapping(target = "unitPrice", source = "item.productVariant.price")
    OrderItem toOrderItem(CartItem item, Order order);
}
