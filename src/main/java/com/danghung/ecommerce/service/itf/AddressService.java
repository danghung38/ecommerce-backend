package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.CreateAddressRequest;
import com.danghung.ecommerce.dto.response.AddressResponse;
import jakarta.validation.Valid;

import java.util.List;

public interface AddressService {
    List<AddressResponse> getMyAddresses();

    AddressResponse createAddress(CreateAddressRequest createAddressRequest);

    AddressResponse setDefaultAddress(String addressId);
}
