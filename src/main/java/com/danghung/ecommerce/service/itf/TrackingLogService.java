package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.response.TrackingLogResponse;
import java.util.List;

public interface TrackingLogService {
    List<TrackingLogResponse> getByTrackingNumber(String trackingNumber);
}
