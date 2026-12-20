package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.CarrierRequest;
import com.danghung.ecommerce.dto.request.UpdateStatusRequest;
import com.danghung.ecommerce.dto.response.CarrierResponse;
import com.danghung.ecommerce.entity.Address;
import com.danghung.ecommerce.entity.Carrier;

import java.math.BigDecimal;
import java.util.List;

public interface CarrierService {
    Carrier selectCarrier(Address address, long totalWeightGram);

    BigDecimal calculateShippingFee(Carrier carrier, Address address, long totalWeightGram);

    CarrierResponse create(CarrierRequest request);

    List<CarrierResponse> getAll();

    CarrierResponse update(String carrierId, CarrierRequest request);

    CarrierResponse updateStatus(String carrierId, UpdateStatusRequest request);

    void delete(String carrierId, Long version);
}
