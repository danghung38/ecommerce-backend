package com.danghung.ecommerce.dto.response;

import lombok.Builder;

@Builder
public record AddressResponse(
        String id,
        String recipientName,
        String recipientPhone,
        String province,
        String ward,
        String addressLine,
        Boolean isDefault) {}
