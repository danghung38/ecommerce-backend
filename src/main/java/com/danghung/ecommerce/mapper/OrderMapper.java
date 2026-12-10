package com.danghung.ecommerce.mapper;

import com.danghung.ecommerce.dto.request.*;
import com.danghung.ecommerce.dto.response.*;
import com.danghung.ecommerce.entity.*;
import org.mapstruct.*;
import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    OrderSummaryRequest toSummaryRequest(OrderCreationRequest request);

    @Mapping(target = "productVariantId", source = "productVariant.id")
    @Mapping(target = "lineTotal", expression = "java(item.getUnitPrice().multiply(java.math.BigDecimal.valueOf(item.getQuantity())))")
    OrderItemResponse toItemResponse(OrderItem item);

    @Mapping(target = "carrierId", source = "order.carrier.id")
    @Mapping(target = "voucherId", source = "order.voucher.id")
    OrderResponse toResponse(Order order, List<OrderItemResponse> items);

    @Mapping(target = "carrierId", source = "order.carrier.id")
    @Mapping(target = "carrierName", source = "order.carrier.name")
    @Mapping(target = "voucherId", source = "order.voucher.id")
    OrderSummaryResponse toSummaryResponse(Order order, List<CartItemResponse> items, boolean canCheckout);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "order", source = "order")
    @Mapping(target = "productVariant", source = "item.productVariant")
    @Mapping(target = "productName", source = "item.productVariant.product.name")
    @Mapping(target = "variantName", source = "item.productVariant.variantName")
    @Mapping(target = "quantity", source = "item.quantity")
    @Mapping(target = "unitPrice", source = "item.productVariant.price")
    OrderItem toOrderItem(CartItem item, Order order);
}
