package com.danghung.ecommerce.service.impl;

import com.danghung.ecommerce.dto.request.CarrierRequest;
import com.danghung.ecommerce.dto.request.UpdateStatusRequest;
import com.danghung.ecommerce.dto.response.CarrierResponse;
import com.danghung.ecommerce.entity.Carrier;
import com.danghung.ecommerce.exception.AppException;
import com.danghung.ecommerce.exception.ErrorCode;
import com.danghung.ecommerce.mapper.CarrierMapper;
import com.danghung.ecommerce.repository.CarrierRepository;
import com.danghung.ecommerce.service.itf.CarrierService;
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
public class CarrierServiceImpl implements CarrierService {
    CarrierRepository carrierRepository;
    CarrierMapper carrierMapper;

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public CarrierResponse create(CarrierRequest request) {
        Carrier carrier = carrierRepository.findByNameIgnoreCase(request.name()).orElseGet(Carrier::new);
        if (carrier.getId() != null && !Boolean.TRUE.equals(carrier.getDeleted())) {
            throw new AppException(ErrorCode.CARRIER_NAME_EXISTED);
        }
        carrierMapper.update(request, carrier);
        carrier.setDeleted(false);
        carrier.setIsActive(true);
        return carrierMapper.toResponse(carrierRepository.save(carrier));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarrierResponse> getAvailable() {
        return carrierRepository.findAllNotDeleted(true).stream()
                .map(carrierMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<CarrierResponse> getAll() {
        return carrierRepository.findAllNotDeleted(false).stream()
                .map(carrierMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public CarrierResponse update(String carrierId, CarrierRequest request) {
        Carrier carrier = getCarrierForUpdate(carrierId);
        if (carrierRepository.existsByNameIgnoreCaseAndIdNot(request.name(), carrierId)) {
            throw new AppException(ErrorCode.CARRIER_NAME_EXISTED);
        }
        carrierMapper.update(request, carrier);
        return carrierMapper.toResponse(carrier);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public CarrierResponse updateStatus(String carrierId, UpdateStatusRequest request) {
        Carrier carrier = getCarrierForUpdate(carrierId);
        carrier.setIsActive(request.isActive());
        return carrierMapper.toResponse(carrier);
    }

    @Override
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(String carrierId) {
        getCarrierForUpdate(carrierId).setDeleted(true);
    }

    private Carrier getCarrierForUpdate(String carrierId) {
        return carrierRepository.findByIdForUpdate(carrierId)
                .orElseThrow(() -> new AppException(ErrorCode.CARRIER_NOT_FOUND));
    }
}
