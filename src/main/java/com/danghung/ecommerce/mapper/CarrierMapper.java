package com.danghung.ecommerce.mapper;

import com.danghung.ecommerce.dto.request.CreateCarrierRequest;
import com.danghung.ecommerce.dto.response.CarrierResponse;
import com.danghung.ecommerce.entity.Carrier;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CarrierMapper {
    Carrier toEntity(CreateCarrierRequest request);

    CarrierResponse toResponse(Carrier carrier);
}
