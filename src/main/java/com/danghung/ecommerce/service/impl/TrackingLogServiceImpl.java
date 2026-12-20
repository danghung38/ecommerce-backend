package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.response.TrackingLogResponse;
import com.danghung.ecommerce.mapper.TrackingLogMapper;
import com.danghung.ecommerce.repository.TrackingLogRepository;

import java.util.List;
import java.util.Locale;

import com.danghung.ecommerce.service.itf.TrackingLogService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TrackingLogServiceImpl implements TrackingLogService {
    TrackingLogRepository trackingLogRepository;
    TrackingLogMapper trackingLogMapper;

    @Override
    @Transactional(readOnly = true)
    public List<TrackingLogResponse> getByTrackingNumber(String trackingNumber) {
        return trackingLogRepository.findByTrackingNumber(trackingNumber.trim().toUpperCase(Locale.ROOT))
                                    .stream().map(trackingLogMapper::toResponse).toList();
    }
}
