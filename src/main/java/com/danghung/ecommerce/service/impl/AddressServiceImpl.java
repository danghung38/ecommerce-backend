package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.request.CreateAddressRequest;
import com.danghung.ecommerce.dto.request.UpdateAddressRequest;
import com.danghung.ecommerce.dto.response.AddressResponse;
import com.danghung.ecommerce.entity.Address;
import com.danghung.ecommerce.entity.User;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.mapper.AddressMapper;
import com.danghung.ecommerce.repository.AddressRepository;
import com.danghung.ecommerce.repository.UserRepository;
import com.danghung.ecommerce.service.itf.AddressService;
import com.danghung.ecommerce.utils.CurrentUserProvider;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AddressServiceImpl implements AddressService {

    CurrentUserProvider currentUserProvider;
    AddressRepository addressRepository;
    UserRepository userRepository;
    AddressMapper addressMapper;

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getMyAddresses() {
        return addressRepository.findByUserId(currentUserProvider.getCurrentUserId())
                .stream()
                .map(addressMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public AddressResponse createAddress(CreateAddressRequest request) {
        userRepository.findByIdForUpdate(currentUserProvider.getCurrentUserId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        User currentUser = currentUserProvider.getCurrentUser();
        if (addressRepository.countByUser_IdAndDeletedFalse(currentUser.getId()) >= 10) {
            throw new AppException(ErrorCode.ADDRESS_LIMIT_EXCEEDED);
        }
        var currentDefault = addressRepository.findByUser_IdAndIsDefaultTrueAndDeletedFalse(currentUser.getId());

        boolean isDefault = currentDefault.isEmpty() || Boolean.TRUE.equals(request.isDefault());
        if (isDefault) {
            currentDefault.ifPresent(a -> a.setIsDefault(false));
        }

        Address address = addressMapper.toEntity(request);
        address.setUser(currentUser);
        address.setIsDefault(isDefault);

        return addressMapper.toResponse(addressRepository.save(address));
    }

    @Override
    @Transactional
    @PreAuthorize("isAuthenticated()")
    public AddressResponse updateAddress(String addressId, UpdateAddressRequest request) {
        Address address = addressRepository.findByIdAndUser_IdAndDeletedFalse(
                        addressId, currentUserProvider.getCurrentUserId())
                .orElseThrow(() -> new AppException(ErrorCode.ADDRESS_NOT_FOUND));
        addressMapper.update(request, address);
        return addressMapper.toResponse(address);
    }

    @Override
    @Transactional
    public AddressResponse setDefaultAddress(String addressId) {
        String userId = currentUserProvider.getCurrentUserId();

        Address address = addressRepository.findByIdAndUser_IdAndDeletedFalse(addressId, userId)
                                           .orElseThrow(() -> new AppException(ErrorCode.ADDRESS_NOT_FOUND));

        if (!Boolean.TRUE.equals(address.getIsDefault())) {
            addressRepository.findByUser_IdAndIsDefaultTrueAndDeletedFalse(userId)
                             .ifPresent(old -> old.setIsDefault(false));
            address.setIsDefault(true);
        }

        return addressMapper.toResponse(address);
    }
}
