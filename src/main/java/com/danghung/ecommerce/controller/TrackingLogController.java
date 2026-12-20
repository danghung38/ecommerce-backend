package com.danghung.ecommerce.controller;

import io.swagger.v3.oas.annotations.Operation;

import com.danghung.ecommerce.dto.response.ApiResponse;
import com.danghung.ecommerce.dto.response.TrackingLogResponse;
import com.danghung.ecommerce.service.itf.TrackingLogService;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tracking-logs")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Tracking Logs")
public class TrackingLogController {
    TrackingLogService trackingLogService;

    @Operation(summary = "Look up shipment history by tracking number")
    @GetMapping("/{trackingNumber}")
    public ApiResponse<List<TrackingLogResponse>> getByTrackingNumber(@PathVariable String trackingNumber) {
        return ApiResponse.<List<TrackingLogResponse>>builder()
                          .message("Get successful shipment history")
                          .result(trackingLogService.getByTrackingNumber(trackingNumber))
                          .build();
    }
}
