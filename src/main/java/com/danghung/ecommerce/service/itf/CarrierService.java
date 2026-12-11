package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.CarrierRequest;
import com.danghung.ecommerce.dto.request.UpdateStatusRequest;
import com.danghung.ecommerce.dto.response.CarrierResponse;

import java.util.List;

public interface CarrierService {
    CarrierResponse create(CarrierRequest request);

    List<CarrierResponse> getAvailable();

    List<CarrierResponse> getAll();

    CarrierResponse update(String carrierId, CarrierRequest request);

    CarrierResponse updateStatus(String carrierId, UpdateStatusRequest request);

    void delete(String carrierId);
}
