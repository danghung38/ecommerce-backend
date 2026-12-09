package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.CreateAddressRequest;
import com.danghung.ecommerce.dto.response.AddressResponse;
import jakarta.validation.Valid;

public interface AddressService {
    AddressResponse createAddress(CreateAddressRequest createAddressRequest);

    AddressResponse setDefaultAddress(String addressId);
}
