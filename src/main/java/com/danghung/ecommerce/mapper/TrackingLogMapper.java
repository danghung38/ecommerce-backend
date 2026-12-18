package com.danghung.ecommerce.mapper;

import com.danghung.ecommerce.dto.response.TrackingLogResponse;
import com.danghung.ecommerce.entity.TrackingLog;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TrackingLogMapper {
    TrackingLogResponse toResponse(TrackingLog trackingLog);
}
