package com.danghung.ecommerce.service.itf;

import com.danghung.ecommerce.dto.request.CreateAddressRequest;
import com.danghung.ecommerce.dto.request.UpdateAddressRequest;
import com.danghung.ecommerce.dto.response.AddressResponse;

import java.util.List;

public interface AddressService {
    List<AddressResponse> getMyAddresses();

    AddressResponse createAddress(CreateAddressRequest createAddressRequest);

    AddressResponse updateAddress(String addressId, UpdateAddressRequest request);

    AddressResponse setDefaultAddress(String addressId);
}
