package com.danghung.ecommerce.mapper;

import com.danghung.ecommerce.dto.request.CreateAddressRequest;
import com.danghung.ecommerce.dto.request.UpdateAddressRequest;
import com.danghung.ecommerce.dto.response.AddressResponse;
import com.danghung.ecommerce.entity.Address;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface AddressMapper {
    Address toEntity(CreateAddressRequest request);

    AddressResponse toResponse(Address address);

    void update(UpdateAddressRequest request, @MappingTarget Address address);
}
