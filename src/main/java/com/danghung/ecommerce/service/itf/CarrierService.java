package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.CreateCarrierRequest;
import com.danghung.ecommerce.dto.response.CarrierResponse;

import java.util.List;

public interface CarrierService {
    CarrierResponse create(CreateCarrierRequest request);

    List<CarrierResponse> getAvailable();
}
