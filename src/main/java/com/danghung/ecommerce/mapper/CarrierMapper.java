package com.danghung.ecommerce.mapper;

import com.danghung.ecommerce.dto.request.CarrierRequest;
import com.danghung.ecommerce.dto.response.CarrierResponse;
import com.danghung.ecommerce.entity.Carrier;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CarrierMapper {
    void update(CarrierRequest request, @MappingTarget Carrier carrier);

    CarrierResponse toResponse(Carrier carrier);
}
